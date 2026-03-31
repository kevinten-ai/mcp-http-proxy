package com.example.mcpproxy.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ToolCallResponse单元测试
 */
class ToolCallResponseTest {

    @Test
    @DisplayName("应该创建成功的响应")
    void shouldCreateSuccessResponse() {
        // Given
        Object data = Map.of("result", "success");
        LocalDateTime beforeCreation = LocalDateTime.now();

        // When
        ToolCallResponse response = ToolCallResponse.success(data);

        // Then
        assertTrue(response.isSuccess());
        assertEquals(data, response.getData());
        assertNull(response.getError());
        assertNull(response.getErrorCode());
        assertNotNull(response.getTimestamp());
        assertTrue(response.getTimestamp().isAfter(beforeCreation) ||
                  response.getTimestamp().equals(beforeCreation));
    }

    @Test
    @DisplayName("应该创建错误响应")
    void shouldCreateErrorResponse() {
        // Given
        String error = "Test error";
        String errorCode = "TEST_ERROR";
        LocalDateTime beforeCreation = LocalDateTime.now();

        // When
        ToolCallResponse response = ToolCallResponse.error(error, errorCode);

        // Then
        assertFalse(response.isSuccess());
        assertNull(response.getData());
        assertEquals(error, response.getError());
        assertEquals(errorCode, response.getErrorCode());
        assertNotNull(response.getTimestamp());
        assertTrue(response.getTimestamp().isAfter(beforeCreation) ||
                  response.getTimestamp().equals(beforeCreation));
    }

    @Test
    @DisplayName("应该设置请求ID和处理时间")
    void shouldSetRequestIdAndProcessingTime() {
        // Given
        ToolCallResponse response = new ToolCallResponse();
        String requestId = "test-request-123";
        Long processingTime = 1500L;

        // When
        response.setRequestId(requestId);
        response.setProcessingTime(processingTime);

        // Then
        assertEquals(requestId, response.getRequestId());
        assertEquals(processingTime, response.getProcessingTime());
    }

    @Test
    @DisplayName("应该设置元数据")
    void shouldSetMetadata() {
        // Given
        ToolCallResponse response = new ToolCallResponse();
        Map<String, Object> metadata = Map.of(
            "userAgent", "test-client",
            "version", "1.0.0"
        );

        // When
        response.setMetadata(metadata);

        // Then
        assertEquals(metadata, response.getMetadata());
    }

    @Test
    @DisplayName("应该正确转换为字符串")
    void shouldConvertToString() {
        // Given
        ToolCallResponse response = ToolCallResponse.success("test data");
        response.setRequestId("req-123");
        response.setProcessingTime(1000L);

        // When
        String string = response.toString();

        // Then
        assertTrue(string.contains("ToolCallResponse"));
        assertTrue(string.contains("success=true"));
        assertTrue(string.contains("requestId='req-123'"));
        assertTrue(string.contains("processingTime=1000"));
    }
}



