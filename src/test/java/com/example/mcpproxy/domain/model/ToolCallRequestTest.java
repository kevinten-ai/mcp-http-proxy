package com.example.mcpproxy.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ToolCallRequest单元测试
 */
class ToolCallRequestTest {

    private final Validator validator;

    public ToolCallRequestTest() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        this.validator = factory.getValidator();
    }

    @Test
    @DisplayName("应该成功创建有效的工具调用请求")
    void shouldCreateValidToolCallRequest() {
        // Given
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("param1", "value1");
        parameters.put("param2", 123);

        ToolCallRequest request = new ToolCallRequest();
        request.setServerUrl("https://mcp.example.com");
        request.setToolName("test_tool");
        request.setParameters(parameters);
        request.setTransport("http");
        request.setTimeout(30000L);

        // When & Then
        assertEquals("https://mcp.example.com", request.getServerUrl());
        assertEquals("test_tool", request.getToolName());
        assertEquals(parameters, request.getParameters());
        assertEquals("http", request.getTransport());
        assertEquals(30000L, request.getTimeout());

        // 验证约束
        var violations = validator.validate(request);
        assertTrue(violations.isEmpty(), "请求应该通过所有验证");
    }

    @Test
    @DisplayName("应该验证服务器URL格式")
    void shouldValidateServerUrl() {
        ToolCallRequest request = new ToolCallRequest();
        request.setServerUrl("invalid-url");
        request.setToolName("test_tool");
        request.setParameters(new HashMap<>());

        var violations = validator.validate(request);
        assertFalse(violations.isEmpty(), "应该检测到无效的URL格式");
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("有效的HTTP/HTTPS地址")));
    }

    @Test
    @DisplayName("应该验证必填字段")
    void shouldValidateRequiredFields() {
        ToolCallRequest request = new ToolCallRequest();
        // 不设置任何字段

        var violations = validator.validate(request);
        assertFalse(violations.isEmpty(), "应该检测到必填字段缺失");

        boolean hasServerUrlViolation = violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("serverUrl"));
        boolean hasToolNameViolation = violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("toolName"));
        boolean hasParametersViolation = violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("parameters"));

        assertTrue(hasServerUrlViolation, "应该检测到服务器URL为空");
        assertTrue(hasToolNameViolation, "应该检测到工具名称为空");
        assertTrue(hasParametersViolation, "应该检测到参数为空");
    }

    @Test
    @DisplayName("应该验证传输协议")
    void shouldValidateTransportProtocol() {
        ToolCallRequest request = new ToolCallRequest();
        request.setServerUrl("https://mcp.example.com");
        request.setToolName("test_tool");
        request.setParameters(new HashMap<>());
        request.setTransport("invalid");

        var violations = validator.validate(request);
        assertFalse(violations.isEmpty(), "应该检测到无效的传输协议");
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("必须是http或sse")));
    }

    @Test
    @DisplayName("应该验证超时时间")
    void shouldValidateTimeout() {
        ToolCallRequest request = new ToolCallRequest();
        request.setServerUrl("https://mcp.example.com");
        request.setToolName("test_tool");
        request.setParameters(new HashMap<>());
        request.setTimeout(-1L);

        var violations = validator.validate(request);
        assertFalse(violations.isEmpty(), "应该检测到无效的超时时间");
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("必须大于0")));
    }

    @Test
    @DisplayName("应该使用构造函数创建请求")
    void shouldCreateRequestUsingConstructor() {
        Map<String, Object> parameters = Map.of("key", "value");

        ToolCallRequest request = new ToolCallRequest(
            "https://mcp.example.com",
            "test_tool",
            parameters
        );

        assertEquals("https://mcp.example.com", request.getServerUrl());
        assertEquals("test_tool", request.getToolName());
        assertEquals(parameters, request.getParameters());
        assertEquals("http", request.getTransport()); // 默认值
        assertEquals(30000L, request.getTimeout()); // 默认值
    }
}



