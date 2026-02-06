package com.example.mcpproxy.interfaces.rest;

import com.example.mcpproxy.domain.model.ToolCallRequest;
import com.example.mcpproxy.domain.model.ToolCallResponse;
import com.example.mcpproxy.domain.service.McpProxyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * MCP代理REST控制器
 *
 * 提供MCP工具调用的HTTP接口
 */
@RestController
@RequestMapping("/mcp")
@Tag(name = "MCP Proxy", description = "MCP工具调用代理接口")
public class McpProxyController {

    private static final Logger logger = LoggerFactory.getLogger(McpProxyController.class);

    private final McpProxyService mcpProxyService;

    public McpProxyController(McpProxyService mcpProxyService) {
        this.mcpProxyService = mcpProxyService;
    }

    /**
     * 调用MCP工具
     */
    @PostMapping(value = "/tools/call", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "调用MCP工具", description = "通过代理调用指定的MCP工具")
    public ResponseEntity<ToolCallResponse> callTool(@Valid @RequestBody ToolCallRequest request) {
        logger.info("收到工具调用请求: serverUrl={}, toolName={}, transport={}",
                   request.getServerUrl(), request.getToolName(), request.getTransport());

        try {
            // 验证请求
            mcpProxyService.validateRequest(request);

            // 检查服务器访问权限
            if (!mcpProxyService.isServerAllowed(request.getServerUrl())) {
                logger.warn("拒绝访问未授权的服务器: {}", request.getServerUrl());
                ToolCallResponse errorResponse = ToolCallResponse.error(
                    "服务器访问被拒绝", "ACCESS_DENIED");
                return ResponseEntity.status(403).body(errorResponse);
            }

            // 调用工具
            ToolCallResponse response = mcpProxyService.callTool(request);

            if (response.isSuccess()) {
                logger.info("工具调用成功: requestId={}, processingTime={}ms",
                           response.getRequestId(), response.getProcessingTime());
                return ResponseEntity.ok(response);
            } else {
                logger.warn("工具调用失败: requestId={}, errorCode={}",
                           response.getRequestId(), response.getErrorCode());
                return ResponseEntity.status(500).body(response);
            }

        } catch (IllegalArgumentException e) {
            logger.warn("请求参数验证失败: {}", e.getMessage());
            ToolCallResponse errorResponse = ToolCallResponse.error(e.getMessage(), "INVALID_REQUEST");
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            logger.error("工具调用过程中发生未知错误", e);
            ToolCallResponse errorResponse = ToolCallResponse.error(
                "内部服务器错误", "INTERNAL_ERROR");
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查MCP代理服务健康状态")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("MCP Proxy is running");
    }
}



