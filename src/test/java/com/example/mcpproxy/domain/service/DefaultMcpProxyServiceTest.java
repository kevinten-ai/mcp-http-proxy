package com.example.mcpproxy.domain.service;

import com.example.mcpproxy.domain.model.ToolCallRequest;
import com.example.mcpproxy.domain.model.ToolCallResponse;
import com.example.mcpproxy.infrastructure.config.McpConfiguration;
import com.example.mcpproxy.infrastructure.mcp.McpClientManager;
import com.example.mcpproxy.infrastructure.monitoring.McpMetricsService;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * DefaultMcpProxyService单元测试
 */
class DefaultMcpProxyServiceTest {

    @Mock
    private McpClientManager clientManager;

    @Mock
    private McpConfiguration config;

    @Mock
    private McpMetricsService metricsService;

    @Mock
    private McpSyncClient mockClient;

    @Mock
    private McpConfiguration.Proxy proxyConfig;

    @Mock
    private McpConfiguration.Security securityConfig;

    @Mock
    private McpConfiguration.Retry retryConfig;

    private DefaultMcpProxyService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // 配置mock
        when(config.getProxy()).thenReturn(proxyConfig);
        when(config.getSecurity()).thenReturn(securityConfig);
        when(proxyConfig.getAllowedDomains()).thenReturn(List.of("localhost", "*.example.com"));
        when(proxyConfig.getRetry()).thenReturn(retryConfig);
        when(retryConfig.getMaxAttempts()).thenReturn(3);
        when(retryConfig.getBackoffMultiplier()).thenReturn(2.0);
        when(securityConfig.getMaxParameterDepth()).thenReturn(10);
        when(securityConfig.getMaxParameterSize()).thenReturn(1048576);

        service = new DefaultMcpProxyService(clientManager, config, metricsService);
    }

    @Test
    @DisplayName("应该成功调用工具")
    void shouldCallToolSuccessfully() throws Exception {
        // Given
        ToolCallRequest request = createValidRequest();
        McpSchema.CallToolResult mockResult = mock(McpSchema.CallToolResult.class);
        McpSchema.TextContent textContent = new McpSchema.TextContent("success");
        when(mockResult.content()).thenReturn(List.of(textContent));

        when(clientManager.getClient(anyString(), anyString(), anyLong())).thenReturn(mockClient);
        when(mockClient.callTool(any())).thenReturn(mockResult);
        when(metricsService.startToolCall()).thenReturn(mock(io.micrometer.core.instrument.Timer.Sample.class));

        // When
        ToolCallResponse response = service.callTool(request);

        // Then
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        assertNotNull(response.getRequestId());
        assertTrue(response.getProcessingTime() >= 0);
        verify(metricsService).recordSuccessfulCall(any(), anyLong());
    }

    @Test
    @DisplayName("应该验证请求参数")
    void shouldValidateRequest() {
        // Given - 无效请求（缺少必需字段）
        ToolCallRequest invalidRequest = new ToolCallRequest();

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> service.validateRequest(invalidRequest));
    }

    @Test
    @DisplayName("应该允许有效的服务器URL")
    void shouldAllowValidServerUrl() {
        // Given
        List<String> validUrls = List.of(
            "https://mcp.example.com",
            "http://localhost:8080",
            "https://sub.example.com"
        );

        // When & Then
        for (String url : validUrls) {
            assertTrue(service.isServerAllowed(url), "应该允许URL: " + url);
        }
    }

    @Test
    @DisplayName("应该拒绝无效的服务器URL")
    void shouldRejectInvalidServerUrl() {
        // Given
        List<String> invalidUrls = List.of(
            "http://10.0.0.1", // 内网IP
            "https://192.168.1.1", // 内网IP
            "http://invalid.domain", // 不允许的域名
            "ftp://example.com" // 不支持的协议
        );

        // When & Then
        for (String url : invalidUrls) {
            assertFalse(service.isServerAllowed(url), "应该拒绝URL: " + url);
        }
    }

    @Test
    @DisplayName("应该验证参数深度约束")
    void shouldValidateParameterDepth() {
        // Given
        ToolCallRequest request = createValidRequest();

        // 创建深度嵌套的参数
        Map<String, Object> deepNested = new HashMap<>();
        Map<String, Object> current = deepNested;
        for (int i = 0; i < 15; i++) { // 超过最大深度10
            Map<String, Object> next = new HashMap<>();
            current.put("nested", next);
            current = next;
        }
        request.setParameters(deepNested);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> service.validateRequest(request));
    }

    @Test
    @DisplayName("应该验证参数大小约束")
    void shouldValidateParameterSize() {
        // Given
        ToolCallRequest request = createValidRequest();

        // 创建超大参数
        StringBuilder largeParam = new StringBuilder();
        for (int i = 0; i < 2000000; i++) { // 大于1MB限制
            largeParam.append("x");
        }
        request.setParameters(Map.of("largeParam", largeParam.toString()));

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> service.validateRequest(request));
    }

    private ToolCallRequest createValidRequest() {
        ToolCallRequest request = new ToolCallRequest();
        request.setServerUrl("https://mcp.example.com");
        request.setToolName("test_tool");
        request.setParameters(Map.of("param1", "value1"));
        request.setTransport("http");
        request.setTimeout(30000L);
        return request;
    }
}



