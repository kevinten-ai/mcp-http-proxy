package com.example.mcpproxy;

import com.example.mcpproxy.domain.model.ToolCallRequest;
import com.example.mcpproxy.domain.model.ToolCallResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * MCP HTTP代理集成测试
 */
@SpringBootTest(classes = McpHttpProxyApplication.class)
@AutoConfigureMockMvc
@AutoConfigureWebMvc
class McpHttpProxyIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void contextLoads() {
        // 验证Spring上下文能够正常加载
        assertNotNull(mockMvc);
        assertNotNull(objectMapper);
    }

    @Test
    void shouldReturnHealthStatus() throws Exception {
        mockMvc.perform(get("/management/health"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("mcp-http-proxy"));
    }

    @Test
    void shouldValidateToolCallRequest() throws Exception {
        // Given - 无效的请求（缺少必需字段）
        ToolCallRequest invalidRequest = new ToolCallRequest();

        // When & Then
        mockMvc.perform(post("/mcp/tools/call")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"));
    }

    @Test
    void shouldRejectUnauthorizedServerUrl() throws Exception {
        // Given - 不允许的服务器URL
        ToolCallRequest request = new ToolCallRequest();
        request.setServerUrl("http://10.0.0.1"); // 内网IP
        request.setToolName("test_tool");
        request.setParameters(Map.of("param", "value"));

        // When & Then
        mockMvc.perform(post("/mcp/tools/call")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("ACCESS_DENIED"));
    }

    @Test
    void shouldReturnSystemStatus() throws Exception {
        MvcResult result = mockMvc.perform(get("/management/status"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        assertNotNull(responseBody);

        // 解析响应
        Map<?, ?> response = objectMapper.readValue(responseBody, Map.class);
        assertEquals("UP", response.get("status"));
        assertNotNull(response.get("timestamp"));
        assertNotNull(response.get("metrics"));
        assertNotNull(response.get("cache"));
    }

    @Test
    void shouldReturnCacheStats() throws Exception {
        mockMvc.perform(get("/management/cache/stats"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.size").exists())
                .andExpect(jsonPath("$.maxSize").exists())
                .andExpect(jsonPath("$.hitRate").exists());
    }
}



