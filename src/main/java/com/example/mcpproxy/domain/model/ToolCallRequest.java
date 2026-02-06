package com.example.mcpproxy.domain.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.util.Map;

/**
 * MCP工具调用请求模型
 */
public class ToolCallRequest {

    /**
     * MCP服务器URL
     */
    @NotBlank(message = "服务器URL不能为空")
    @Pattern(regexp = "^https?://.+", message = "服务器URL必须是有效的HTTP/HTTPS地址")
    private String serverUrl;

    /**
     * 工具名称
     */
    @NotBlank(message = "工具名称不能为空")
    private String toolName;

    /**
     * 工具参数
     */
    @NotNull(message = "工具参数不能为空")
    private Map<String, Object> parameters;

    /**
     * 传输协议类型
     * http: HTTP Streamable
     * sse: Server-Sent Events
     */
    @NotBlank(message = "传输协议不能为空")
    @Pattern(regexp = "^(http|sse)$", message = "传输协议必须是http或sse")
    private String transport = "http";

    /**
     * 请求超时时间(毫秒)
     */
    @Positive(message = "超时时间必须大于0")
    private Long timeout = 30000L;

    /**
     * 请求头
     */
    private Map<String, String> headers;

    // Constructors
    public ToolCallRequest() {}

    public ToolCallRequest(String serverUrl, String toolName, Map<String, Object> parameters) {
        this.serverUrl = serverUrl;
        this.toolName = toolName;
        this.parameters = parameters;
    }

    // Getters and Setters
    public String getServerUrl() {
        return serverUrl;
    }

    public void setServerUrl(String serverUrl) {
        this.serverUrl = serverUrl;
    }

    public String getToolName() {
        return toolName;
    }

    public void setToolName(String toolName) {
        this.toolName = toolName;
    }

    public Map<String, Object> getParameters() {
        return parameters;
    }

    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters;
    }

    public String getTransport() {
        return transport;
    }

    public void setTransport(String transport) {
        this.transport = transport;
    }

    public Long getTimeout() {
        return timeout;
    }

    public void setTimeout(Long timeout) {
        this.timeout = timeout;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public void setHeaders(Map<String, String> headers) {
        this.headers = headers;
    }

    @Override
    public String toString() {
        return "ToolCallRequest{" +
                "serverUrl='" + serverUrl + '\'' +
                ", toolName='" + toolName + '\'' +
                ", transport='" + transport + '\'' +
                ", timeout=" + timeout +
                '}';
    }
}



