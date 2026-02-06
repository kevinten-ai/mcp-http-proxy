package com.example.mcpproxy.domain.model;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * MCP工具调用响应模型
 */
public class ToolCallResponse {

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 响应数据
     */
    private Object data;

    /**
     * 错误信息
     */
    private String error;

    /**
     * 错误代码
     */
    private String errorCode;

    /**
     * 请求ID
     */
    private String requestId;

    /**
     * 处理时间(毫秒)
     */
    private Long processingTime;

    /**
     * 响应时间戳
     */
    private LocalDateTime timestamp;

    /**
     * 额外元数据
     */
    private Map<String, Object> metadata;

    // Constructors
    public ToolCallResponse() {
        this.timestamp = LocalDateTime.now();
    }

    public ToolCallResponse(boolean success, Object data) {
        this();
        this.success = success;
        this.data = data;
    }

    public ToolCallResponse(boolean success, String error, String errorCode) {
        this();
        this.success = success;
        this.error = error;
        this.errorCode = errorCode;
    }

    // Static factory methods
    public static ToolCallResponse success(Object data) {
        return new ToolCallResponse(true, data);
    }

    public static ToolCallResponse error(String error, String errorCode) {
        return new ToolCallResponse(false, error, errorCode);
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public Long getProcessingTime() {
        return processingTime;
    }

    public void setProcessingTime(Long processingTime) {
        this.processingTime = processingTime;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }

    @Override
    public String toString() {
        return "ToolCallResponse{" +
                "success=" + success +
                ", requestId='" + requestId + '\'' +
                ", processingTime=" + processingTime +
                ", timestamp=" + timestamp +
                '}';
    }
}



