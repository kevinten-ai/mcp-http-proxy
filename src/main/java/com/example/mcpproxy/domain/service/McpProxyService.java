package com.example.mcpproxy.domain.service;

import com.example.mcpproxy.domain.model.ToolCallRequest;
import com.example.mcpproxy.domain.model.ToolCallResponse;

/**
 * MCP代理服务接口
 *
 * 定义MCP工具调用的核心业务逻辑
 */
public interface McpProxyService {

    /**
     * 调用MCP工具
     *
     * @param request 工具调用请求
     * @return 工具调用响应
     */
    ToolCallResponse callTool(ToolCallRequest request);

    /**
     * 验证请求参数
     *
     * @param request 工具调用请求
     * @throws IllegalArgumentException 当参数无效时抛出
     */
    void validateRequest(ToolCallRequest request);

    /**
     * 检查服务器URL是否允许访问
     *
     * @param serverUrl 服务器URL
     * @return 是否允许访问
     */
    boolean isServerAllowed(String serverUrl);

    /**
     * 清理资源
     */
    void cleanup();
}



