package com.example.mcpproxy.domain.service;

import com.example.mcpproxy.domain.model.ToolCallRequest;
import com.example.mcpproxy.domain.model.ToolCallResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * 异步MCP代理服务
 *
 * 提供异步工具调用功能，支持非阻塞操作
 */
@Service
public class AsyncMcpProxyService {

    private static final Logger logger = LoggerFactory.getLogger(AsyncMcpProxyService.class);

    private final McpProxyService proxyService;

    public AsyncMcpProxyService(McpProxyService proxyService) {
        this.proxyService = proxyService;
    }

    /**
     * 异步调用MCP工具
     *
     * @param request 工具调用请求
     * @return 异步结果
     */
    @Async
    public CompletableFuture<ToolCallResponse> callToolAsync(ToolCallRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                logger.debug("开始异步工具调用: serverUrl={}, toolName={}",
                           request.getServerUrl(), request.getToolName());
                return proxyService.callTool(request);
            } catch (Exception e) {
                logger.error("异步工具调用失败", e);
                ToolCallResponse errorResponse = ToolCallResponse.error(
                    "异步调用失败: " + e.getMessage(), "ASYNC_ERROR");
                return errorResponse;
            }
        });
    }

    /**
     * 异步验证请求参数
     *
     * @param request 工具调用请求
     * @return 异步验证结果
     */
    @Async
    public CompletableFuture<Void> validateRequestAsync(ToolCallRequest request) {
        return CompletableFuture.runAsync(() -> {
            proxyService.validateRequest(request);
        });
    }

    /**
     * 异步检查服务器访问权限
     *
     * @param serverUrl 服务器URL
     * @return 异步权限检查结果
     */
    @Async
    public CompletableFuture<Boolean> checkServerAccessAsync(String serverUrl) {
        return CompletableFuture.supplyAsync(() -> proxyService.isServerAllowed(serverUrl));
    }
}



