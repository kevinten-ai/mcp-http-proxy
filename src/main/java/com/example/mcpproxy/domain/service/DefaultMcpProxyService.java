package com.example.mcpproxy.domain.service;

import com.example.mcpproxy.domain.model.ToolCallRequest;
import com.example.mcpproxy.domain.model.ToolCallResponse;
import com.example.mcpproxy.infrastructure.config.McpConfiguration;
import com.example.mcpproxy.infrastructure.mcp.McpClientManager;
import com.example.mcpproxy.infrastructure.monitoring.McpMetricsService;
import com.example.mcpproxy.infrastructure.util.RetryTemplate;
import io.micrometer.core.instrument.Timer;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * 默认的MCP代理服务实现
 *
 * 实现MCP工具调用的核心业务逻辑
 */
@Service
public class DefaultMcpProxyService implements McpProxyService {

    private static final Logger logger = LoggerFactory.getLogger(DefaultMcpProxyService.class);

    private final McpClientManager clientManager;
    private final McpConfiguration config;
    private final McpMetricsService metricsService;

    public DefaultMcpProxyService(McpClientManager clientManager, McpConfiguration config,
                                McpMetricsService metricsService) {
        this.clientManager = clientManager;
        this.config = config;
        this.metricsService = metricsService;
    }

    @Override
    public ToolCallResponse callTool(ToolCallRequest request) {
        String requestId = UUID.randomUUID().toString();
        long startTime = System.currentTimeMillis();

        logger.info("开始处理工具调用请求: requestId={}, serverUrl={}, toolName={}",
                   requestId, request.getServerUrl(), request.getToolName());

        // 开始指标记录
        Timer.Sample sample = metricsService.startToolCall();

        try {
            // 使用重试机制执行工具调用
            McpSchema.CallToolResult result = RetryTemplate.executeWithRetry(
                () -> performToolCall(request),
                config.getProxy().getRetry().getMaxAttempts(),
                config.getProxy().getRetry().getBackoffMultiplier()
            );

            // 处理响应
            ToolCallResponse response = ToolCallResponse.success(result.content());
            response.setRequestId(requestId);
            response.setProcessingTime(System.currentTimeMillis() - startTime);

            // 记录成功指标
            metricsService.recordSuccessfulCall(sample, response.getProcessingTime());

            logger.info("工具调用成功完成: requestId={}, processingTime={}ms",
                       requestId, response.getProcessingTime());

            return response;

        } catch (Exception e) {
            long processingTime = System.currentTimeMillis() - startTime;
            String errorCode = getErrorCode(e);

            // 记录失败指标
            metricsService.recordFailedCall(sample, errorCode);

            logger.error("工具调用失败: requestId={}, processingTime={}ms, errorCode={}, error={}",
                        requestId, processingTime, errorCode, e.getMessage(), e);

            ToolCallResponse errorResponse = ToolCallResponse.error(
                "工具调用失败: " + e.getMessage(),
                errorCode
            );
            errorResponse.setRequestId(requestId);
            errorResponse.setProcessingTime(processingTime);

            return errorResponse;
        }
    }

    @Override
    public void validateRequest(ToolCallRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("请求不能为空");
        }

        if (request.getServerUrl() == null || request.getServerUrl().trim().isEmpty()) {
            throw new IllegalArgumentException("服务器URL不能为空");
        }

        if (request.getToolName() == null || request.getToolName().trim().isEmpty()) {
            throw new IllegalArgumentException("工具名称不能为空");
        }

        if (request.getParameters() == null) {
            throw new IllegalArgumentException("工具参数不能为空");
        }

        // 验证参数深度和大小
        validateParameterConstraints(request.getParameters());

        // 验证传输类型
        if (request.getTransport() != null &&
            !request.getTransport().matches("(?i)^(http|sse)$")) {
            throw new IllegalArgumentException("传输类型必须是http或sse");
        }
    }

    @Override
    public boolean isServerAllowed(String serverUrl) {
        if (config.getProxy().getAllowedDomains().contains("*")) {
            return true;
        }

        try {
            java.net.URI uri = java.net.URI.create(serverUrl);

            // 只允许http和https协议
            String scheme = uri.getScheme();
            if (scheme == null || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
                logger.warn("拒绝不支持的协议: {}", scheme);
                return false;
            }

            String host = uri.getHost();

            if (host == null) {
                return false;
            }

            // 先检查域名白名单（允许localhost等白名单中的内网地址）
            boolean domainAllowed = config.getProxy().getAllowedDomains().stream()
                    .anyMatch(allowedDomain -> matchesDomain(host, allowedDomain));

            if (!domainAllowed) {
                return false;
            }

            // 白名单通过后，检查是否是内网地址（localhost除外）
            if (!"localhost".equalsIgnoreCase(host) && isInternalAddress(host)) {
                logger.warn("拒绝访问内网地址: {}", host);
                return false;
            }

            return true;

        } catch (Exception e) {
            logger.warn("解析服务器URL失败: {}", serverUrl, e);
            return false;
        }
    }

    @Override
    public void cleanup() {
        clientManager.cleanup();
    }

    /**
     * 验证参数约束
     */
    private void validateParameterConstraints(Object parameters) {
        validateParameterConstraints(parameters, 0);
    }

    private void validateParameterConstraints(Object parameters, int depth) {
        if (depth > config.getSecurity().getMaxParameterDepth()) {
            throw new IllegalArgumentException("参数嵌套深度超过限制: " + depth);
        }

        if (parameters == null) {
            return;
        }

        // 检查参数大小 (简单的字符串长度检查)
        String paramString = parameters.toString();
        if (paramString.length() > config.getSecurity().getMaxParameterSize()) {
            throw new IllegalArgumentException("参数大小超过限制: " + paramString.length());
        }

        // 如果是Map或List，递归检查
        if (parameters instanceof java.util.Map<?, ?> map) {
            for (Object value : map.values()) {
                validateParameterConstraints(value, depth + 1);
            }
        } else if (parameters instanceof java.util.List<?> list) {
            for (Object item : list) {
                validateParameterConstraints(item, depth + 1);
            }
        }
    }

    /**
     * 检查是否是内网地址
     */
    private boolean isInternalAddress(String host) {
        try {
            java.net.InetAddress address = java.net.InetAddress.getByName(host);

            // 检查是否是内网IP段
            if (address.isSiteLocalAddress() || address.isLoopbackAddress()) {
                return true;
            }

            // 检查私有IP段
            byte[] bytes = address.getAddress();
            if (bytes.length == 4) { // IPv4
                int b0 = bytes[0] & 0xFF;
                int b1 = bytes[1] & 0xFF;

                // 10.0.0.0/8, 172.16.0.0/12, 192.168.0.0/16
                return (b0 == 10) ||
                       (b0 == 172 && b1 >= 16 && b1 <= 31) ||
                       (b0 == 192 && b1 == 168);
            }

            return false;

        } catch (Exception e) {
            logger.debug("解析主机地址失败: {}", host, e);
            return false;
        }
    }

    /**
     * 检查域名匹配
     */
    private boolean matchesDomain(String host, String allowedDomain) {
        if (allowedDomain.startsWith("*.")) {
            String suffix = allowedDomain.substring(2);
            return host.equals(suffix) || host.endsWith("." + suffix);
        } else {
            return host.equals(allowedDomain);
        }
    }

    /**
     * 执行工具调用
     */
    private McpSchema.CallToolResult performToolCall(ToolCallRequest request) throws Exception {
        // 获取MCP客户端
        McpSyncClient client = clientManager.getClient(
            request.getServerUrl(),
            request.getTransport(),
            request.getTimeout()
        );

        // 构建工具调用参数
        McpSchema.CallToolRequest toolRequest = new McpSchema.CallToolRequest(
            request.getToolName(),
            request.getParameters()
        );

        // 调用工具
        return client.callTool(toolRequest);
    }

    /**
     * 获取错误代码
     */
    private String getErrorCode(Exception e) {
        if (e instanceof io.modelcontextprotocol.spec.McpError) {
            return "MCP_ERROR";
        } else if (e instanceof java.util.concurrent.TimeoutException) {
            return "TIMEOUT";
        } else if (e instanceof java.net.ConnectException) {
            return "CONNECTION_ERROR";
        } else {
            return "UNKNOWN_ERROR";
        }
    }
}
