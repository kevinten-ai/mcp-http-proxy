package com.example.mcpproxy.interfaces.rest;

import com.example.mcpproxy.infrastructure.monitoring.McpMetricsService;
import com.example.mcpproxy.infrastructure.mcp.McpClientManager;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * MCP管理控制器
 *
 * 提供系统监控和管理功能
 */
@RestController
@RequestMapping("/management")
@Tag(name = "MCP Management", description = "MCP代理管理接口")
public class McpManagementController {

    private final McpMetricsService metricsService;
    private final McpClientManager clientManager;

    public McpManagementController(McpMetricsService metricsService, McpClientManager clientManager) {
        this.metricsService = metricsService;
        this.clientManager = clientManager;
    }

    /**
     * 获取系统状态
     */
    @GetMapping(value = "/status", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "获取系统状态", description = "返回MCP代理系统的当前状态和指标")
    public ResponseEntity<Map<String, Object>> getSystemStatus() {
        Map<String, Object> status = new HashMap<>();

        // 基本信息
        status.put("status", "UP");
        status.put("timestamp", System.currentTimeMillis());

        // 指标信息
        McpMetricsService.MetricsSummary summary = metricsService.getMetricsSummary();
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalCalls", summary.getTotalCalls());
        metrics.put("successfulCalls", summary.getSuccessfulCalls());
        metrics.put("failedCalls", summary.getFailedCalls());
        metrics.put("successRate", String.format("%.2f%%", summary.getSuccessRate() * 100));
        status.put("metrics", metrics);

        // 缓存信息
        status.put("cache", summary.getCacheStats());

        return ResponseEntity.ok(status);
    }

    /**
     * 获取缓存统计信息
     */
    @GetMapping(value = "/cache/stats", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "获取缓存统计", description = "返回客户端缓存的详细统计信息")
    public ResponseEntity<Map<String, Object>> getCacheStats() {
        var stats = clientManager.getCacheStats();
        Map<String, Object> cacheInfo = new HashMap<>();
        cacheInfo.put("size", stats.getSize());
        cacheInfo.put("maxSize", stats.getMaxSize());
        cacheInfo.put("hitCount", stats.getHitCount());
        cacheInfo.put("missCount", stats.getMissCount());
        cacheInfo.put("hitRate", String.format("%.2f%%", stats.getHitRate() * 100));
        cacheInfo.put("totalCreated", stats.getTotalCreated());
        cacheInfo.put("totalEvicted", stats.getTotalEvicted());

        return ResponseEntity.ok(cacheInfo);
    }

    /**
     * 健康检查
     */
    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查系统健康状态")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "mcp-http-proxy");
        return ResponseEntity.ok(health);
    }
}



