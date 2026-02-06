package com.example.mcpproxy.infrastructure.monitoring;

import com.example.mcpproxy.infrastructure.mcp.ClientCacheStats;
import com.example.mcpproxy.infrastructure.mcp.McpClientManager;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

/**
 * MCP监控指标服务
 *
 * 收集和暴露MCP代理的性能指标
 */
@Service
public class McpMetricsService {

    // 工具调用计数器
    private final Counter toolCallTotal;
    private final Counter toolCallSuccess;
    private final Counter toolCallError;

    // 错误分类计数器
    private final Counter connectionErrors;
    private final Counter timeoutErrors;
    private final Counter protocolErrors;

    // 性能计时器
    private final Timer toolCallDuration;

    // 缓存指标
    private final AtomicLong cacheSize = new AtomicLong(0);
    private final AtomicLong cacheHitRate = new AtomicLong(0);
    private final AtomicLong totalClientsCreated = new AtomicLong(0);
    private final AtomicLong totalClientsEvicted = new AtomicLong(0);

    private final McpClientManager clientManager;

    public McpMetricsService(MeterRegistry registry, McpClientManager clientManager) {
        this.clientManager = clientManager;

        // 工具调用指标
        toolCallTotal = Counter.builder("mcp.tool.calls.total")
                .description("Total number of tool calls")
                .register(registry);

        toolCallSuccess = Counter.builder("mcp.tool.calls.success")
                .description("Number of successful tool calls")
                .register(registry);

        toolCallError = Counter.builder("mcp.tool.calls.error")
                .description("Number of failed tool calls")
                .register(registry);

        // 错误分类指标
        connectionErrors = Counter.builder("mcp.errors.connection")
                .description("Number of connection errors")
                .register(registry);

        timeoutErrors = Counter.builder("mcp.errors.timeout")
                .description("Number of timeout errors")
                .register(registry);

        protocolErrors = Counter.builder("mcp.errors.protocol")
                .description("Number of protocol errors")
                .register(registry);

        // 性能指标
        toolCallDuration = Timer.builder("mcp.tool.call.duration")
                .description("Tool call duration")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(registry);

        // 缓存指标
        Gauge.builder("mcp.client.cache.size", cacheSize, AtomicLong::get)
                .description("Current size of client cache")
                .register(registry);

        Gauge.builder("mcp.client.cache.hit_rate", cacheHitRate, value -> value.get() / 100.0)
                .description("Client cache hit rate (0.0-1.0)")
                .register(registry);

        Gauge.builder("mcp.clients.created.total", totalClientsCreated, AtomicLong::get)
                .description("Total number of clients created")
                .register(registry);

        Gauge.builder("mcp.clients.evicted.total", totalClientsEvicted, AtomicLong::get)
                .description("Total number of clients evicted")
                .register(registry);
    }

    /**
     * 记录工具调用开始
     */
    public Timer.Sample startToolCall() {
        toolCallTotal.increment();
        return Timer.start();
    }

    /**
     * 记录成功的工具调用
     */
    public void recordSuccessfulCall(Timer.Sample sample, long processingTimeMs) {
        toolCallSuccess.increment();
        sample.stop(toolCallDuration);
        updateCacheMetrics();
    }

    /**
     * 记录失败的工具调用
     */
    public void recordFailedCall(Timer.Sample sample, String errorCode) {
        toolCallError.increment();

        // 分类错误
        switch (errorCode) {
            case "CONNECTION_ERROR" -> connectionErrors.increment();
            case "TIMEOUT" -> timeoutErrors.increment();
            case "MCP_ERROR" -> protocolErrors.increment();
        }

        sample.stop(toolCallDuration);
        updateCacheMetrics();
    }

    /**
     * 更新缓存指标
     */
    private void updateCacheMetrics() {
        ClientCacheStats stats = clientManager.getCacheStats();
        cacheSize.set(stats.getSize());
        cacheHitRate.set((long) (stats.getHitRate() * 100));
        totalClientsCreated.set(stats.getTotalCreated());
        totalClientsEvicted.set(stats.getTotalEvicted());
    }

    /**
     * 获取当前指标摘要
     */
    public MetricsSummary getMetricsSummary() {
        updateCacheMetrics();
        ClientCacheStats cacheStats = clientManager.getCacheStats();

        return new MetricsSummary(
            toolCallTotal.count(),
            toolCallSuccess.count(),
            toolCallError.count(),
            cacheStats
        );
    }

    /**
     * 指标摘要类
     */
    public static class MetricsSummary {
        private final double totalCalls;
        private final double successfulCalls;
        private final double failedCalls;
        private final ClientCacheStats cacheStats;

        public MetricsSummary(double totalCalls, double successfulCalls, double failedCalls,
                            ClientCacheStats cacheStats) {
            this.totalCalls = totalCalls;
            this.successfulCalls = successfulCalls;
            this.failedCalls = failedCalls;
            this.cacheStats = cacheStats;
        }

        public double getTotalCalls() { return totalCalls; }
        public double getSuccessfulCalls() { return successfulCalls; }
        public double getFailedCalls() { return failedCalls; }
        public double getSuccessRate() {
            return totalCalls > 0 ? successfulCalls / totalCalls : 0.0;
        }
        public ClientCacheStats getCacheStats() { return cacheStats; }
    }
}



