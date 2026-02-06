package com.example.mcpproxy.infrastructure.mcp;

import io.modelcontextprotocol.client.McpSyncClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;

/**
 * MCP客户端包装器
 *
 * 提供客户端实例包装、生命周期管理和有效性检查
 */
public class ClientWrapper {

    private static final Logger logger = LoggerFactory.getLogger(ClientWrapper.class);

    private final McpSyncClient client;
    private final String serverUrl;
    private final String transportType;
    private final LocalDateTime createdAt;
    private volatile LocalDateTime lastAccessedAt;
    private volatile boolean closed = false;

    public ClientWrapper(McpSyncClient client, String serverUrl, String transportType) {
        this.client = client;
        this.serverUrl = serverUrl;
        this.transportType = transportType;
        this.createdAt = LocalDateTime.now();
        this.lastAccessedAt = LocalDateTime.now();
    }

    /**
     * 获取客户端实例
     */
    public McpSyncClient getClient() {
        this.lastAccessedAt = LocalDateTime.now();
        return client;
    }

    /**
     * 检查客户端是否仍然有效
     */
    public boolean isValid() {
        if (closed) {
            return false;
        }

        // TODO: 可以添加更复杂的有效性检查逻辑
        // 例如：检查连接状态、最后使用时间等
        return true;
    }

    /**
     * 关闭客户端
     */
    public void close() {
        if (!closed) {
            try {
                client.close();
                logger.debug("MCP客户端已关闭: serverUrl={}, transportType={}",
                           serverUrl, transportType);
            } catch (Exception e) {
                logger.warn("关闭MCP客户端时发生错误: serverUrl={}, transportType={}",
                          serverUrl, transportType, e);
            } finally {
                closed = true;
            }
        }
    }

    /**
     * 获取服务器URL
     */
    public String getServerUrl() {
        return serverUrl;
    }

    /**
     * 获取传输类型
     */
    public String getTransportType() {
        return transportType;
    }

    /**
     * 获取创建时间
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * 获取最后访问时间
     */
    public LocalDateTime getLastAccessedAt() {
        return lastAccessedAt;
    }

    /**
     * 检查是否已关闭
     */
    public boolean isClosed() {
        return closed;
    }

    @Override
    public String toString() {
        return "ClientWrapper{" +
                "serverUrl='" + serverUrl + '\'' +
                ", transportType='" + transportType + '\'' +
                ", createdAt=" + createdAt +
                ", closed=" + closed +
                '}';
    }
}
