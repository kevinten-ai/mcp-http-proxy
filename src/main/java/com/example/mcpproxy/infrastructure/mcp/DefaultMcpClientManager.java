package com.example.mcpproxy.infrastructure.mcp;

import com.example.mcpproxy.infrastructure.config.McpConfiguration;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientSseClientTransport;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 默认的MCP客户端管理器实现
 *
 * 使用官方MCP Java SDK管理客户端实例，支持连接池和缓存
 */
@Component
public class DefaultMcpClientManager implements McpClientManager {

    private static final Logger logger = LoggerFactory.getLogger(DefaultMcpClientManager.class);

    /**
     * 客户端缓存：key格式 "serverUrl:transportType"
     */
    private final Map<String, ClientWrapper> clientCache = new ConcurrentHashMap<>();

    /**
     * 缓存统计信息
     */
    private final ClientCacheStats cacheStats = new ClientCacheStats();

    /**
     * 配置信息
     */
    private final McpConfiguration config;

    public DefaultMcpClientManager(McpConfiguration config) {
        this.config = config;
        this.cacheStats.setMaxSize(config.getProxy().getClientCache().getMaxSize());
    }

    @Override
    public McpSyncClient getClient(String serverUrl, String transportType, long timeoutMs) {
        String cacheKey = buildCacheKey(serverUrl, transportType);

        ClientWrapper wrapper = clientCache.computeIfAbsent(cacheKey, key -> {
            // 检查缓存大小限制
            evictIfNecessary();

            logger.debug("创建新的MCP客户端: serverUrl={}, transportType={}", serverUrl, transportType);
            cacheStats.setTotalCreated(cacheStats.getTotalCreated() + 1);
            return createClient(serverUrl, transportType, timeoutMs);
        });

        if (wrapper == null) {
            cacheStats.setMissCount(cacheStats.getMissCount() + 1);
            throw new RuntimeException("Failed to create MCP client for: " + serverUrl);
        }

        cacheStats.setHitCount(cacheStats.getHitCount() + 1);
        updateClientStats();

        // 检查客户端是否仍然有效
        if (!wrapper.isValid()) {
            logger.warn("客户端已失效，重新创建: {}", cacheKey);
            clientCache.remove(cacheKey);
            return getClient(serverUrl, transportType, timeoutMs);
        }

        return wrapper.getClient();
    }

    /**
     * 如果必要的话，执行LRU淘汰
     */
    private void evictIfNecessary() {
        if (clientCache.size() >= config.getProxy().getClientCache().getMaxSize()) {
            // 找到最久未访问的客户端进行淘汰
            String lruKey = null;
            LocalDateTime oldestAccessTime = LocalDateTime.now();

            for (var entry : clientCache.entrySet()) {
                LocalDateTime lastAccessedAt = entry.getValue().getLastAccessedAt();
                if (lastAccessedAt.isBefore(oldestAccessTime)) {
                    oldestAccessTime = lastAccessedAt;
                    lruKey = entry.getKey();
                }
            }

            if (lruKey != null) {
                ClientWrapper removed = clientCache.remove(lruKey);
                if (removed != null) {
                    removed.close();
                    cacheStats.setTotalEvicted(cacheStats.getTotalEvicted() + 1);
                    logger.debug("LRU淘汰客户端: {}", lruKey);
                }
            }
        }
    }

    @Override
    public void removeClient(String serverUrl, String transportType) {
        String cacheKey = buildCacheKey(serverUrl, transportType);
        ClientWrapper removed = clientCache.remove(cacheKey);
        if (removed != null) {
            removed.close();
            cacheStats.setTotalEvicted(cacheStats.getTotalEvicted() + 1);
            logger.debug("已移除MCP客户端: {}", cacheKey);
        }
    }

    @Override
    public void cleanup() {
        logger.info("清理所有MCP客户端，共{}个", clientCache.size());
        clientCache.values().forEach(ClientWrapper::close);
        clientCache.clear();
        cacheStats.setTotalEvicted(cacheStats.getTotalEvicted() + cacheStats.getSize());
        cacheStats.setSize(0);
    }

    @Override
    public ClientCacheStats getCacheStats() {
        updateClientStats();
        return new ClientCacheStats(
            cacheStats.getSize(),
            cacheStats.getMaxSize(),
            cacheStats.getHitCount(),
            cacheStats.getMissCount(),
            cacheStats.getTotalCreated(),
            cacheStats.getTotalEvicted()
        );
    }

    /**
     * 定时清理过期客户端
     * 每5分钟执行一次
     */
    @Scheduled(fixedRate = 300000) // 5分钟
    public void scheduledCleanup() {
        logger.debug("开始定时清理过期客户端");
        int cleanedCount = cleanupExpiredClients();
        if (cleanedCount > 0) {
            logger.info("定时清理完成，已清理{}个过期客户端", cleanedCount);
        }
    }

    @PreDestroy
    public void destroy() {
        cleanup();
    }

    /**
     * 清理过期客户端
     */
    private int cleanupExpiredClients() {
        int cleanedCount = 0;
        LocalDateTime now = LocalDateTime.now();
        Duration expireDuration = Duration.ofMinutes(config.getProxy().getClientCache().getExpireAfterAccess());

        var iterator = clientCache.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            ClientWrapper wrapper = entry.getValue();

            // 检查是否过期
            if (wrapper.getCreatedAt().plus(expireDuration).isBefore(now)) {
                iterator.remove();
                wrapper.close();
                cacheStats.setTotalEvicted(cacheStats.getTotalEvicted() + 1);
                cleanedCount++;
                logger.debug("清理过期客户端: {}", entry.getKey());
            }
        }

        updateClientStats();
        return cleanedCount;
    }

    /**
     * 创建MCP客户端
     */
    private ClientWrapper createClient(String serverUrl, String transportType, long timeoutMs) {
        try {
            McpSyncClient client = switch (transportType.toLowerCase()) {
                case "http" -> createHttpClient(serverUrl, timeoutMs);
                case "sse" -> createSseClient(serverUrl, timeoutMs);
                default -> throw new IllegalArgumentException("不支持的传输类型: " + transportType);
            };

            // 初始化客户端（执行MCP握手）
            client.initialize();

            return new ClientWrapper(client, serverUrl, transportType);

        } catch (Exception e) {
            logger.error("创建MCP客户端失败: serverUrl={}, transportType={}",
                        serverUrl, transportType, e);
            throw new RuntimeException("Failed to create MCP client", e);
        }
    }

    /**
     * 创建HTTP传输客户端（Streamable HTTP）
     */
    private McpSyncClient createHttpClient(String serverUrl, long timeoutMs) {
        HttpClientStreamableHttpTransport transport =
            HttpClientStreamableHttpTransport.builder(serverUrl).build();

        return McpClient.sync(transport)
                .requestTimeout(Duration.ofMillis(timeoutMs))
                .initializationTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * 创建SSE传输客户端（Server-Sent Events）
     */
    private McpSyncClient createSseClient(String serverUrl, long timeoutMs) {
        HttpClientSseClientTransport transport =
            HttpClientSseClientTransport.builder(serverUrl).build();

        return McpClient.sync(transport)
                .requestTimeout(Duration.ofMillis(timeoutMs))
                .initializationTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * 构建缓存键
     */
    private String buildCacheKey(String serverUrl, String transportType) {
        return serverUrl + ":" + transportType.toLowerCase();
    }

    /**
     * 更新缓存统计信息
     */
    private void updateClientStats() {
        cacheStats.setSize(clientCache.size());
    }
}
