package com.example.mcpproxy.infrastructure.mcp;

import io.modelcontextprotocol.client.McpSyncClient;

/**
 * MCP客户端管理器接口
 *
 * 负责MCP客户端的创建、缓存和生命周期管理
 */
public interface McpClientManager {

    /**
     * 获取或创建MCP客户端
     *
     * @param serverUrl 服务器URL
     * @param transportType 传输类型 (http/sse)
     * @param timeoutMs 超时时间(毫秒)
     * @return MCP同步客户端实例
     */
    McpSyncClient getClient(String serverUrl, String transportType, long timeoutMs);

    /**
     * 移除客户端缓存
     *
     * @param serverUrl 服务器URL
     * @param transportType 传输类型
     */
    void removeClient(String serverUrl, String transportType);

    /**
     * 清理所有客户端
     */
    void cleanup();

    /**
     * 获取缓存统计信息
     *
     * @return 缓存统计信息
     */
    ClientCacheStats getCacheStats();
}



