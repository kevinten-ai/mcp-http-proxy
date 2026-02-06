package com.example.mcpproxy.infrastructure.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Supplier;

/**
 * 重试模板类
 *
 * 提供指数退避重试功能
 */
public class RetryTemplate {

    private static final Logger logger = LoggerFactory.getLogger(RetryTemplate.class);

    /**
     * 执行带重试的操作
     *
     * @param operation 操作函数
     * @param maxAttempts 最大重试次数
     * @param backoffMultiplier 退避倍数
     * @param <T> 返回值类型
     * @return 操作结果
     * @throws Exception 最后一次尝试的异常
     */
    public static <T> T executeWithRetry(Supplier<T> operation, int maxAttempts, double backoffMultiplier) throws Exception {
        Exception lastException = null;
        long delayMs = 1000; // 初始延迟1秒

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return operation.get();
            } catch (Exception e) {
                lastException = e;

                if (attempt == maxAttempts) {
                    logger.warn("重试{}次后仍然失败", maxAttempts, e);
                    break;
                }

                // 检查是否是可重试的异常
                if (!isRetryableException(e)) {
                    logger.debug("不可重试的异常，直接抛出: {}", e.getClass().getSimpleName());
                    throw e;
                }

                logger.warn("第{}次尝试失败，将在{}ms后重试: {}", attempt, delayMs, e.getMessage());

                try {
                    Thread.sleep(delayMs);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("重试被中断", ie);
                }

                delayMs = (long) (delayMs * backoffMultiplier);
            }
        }

        throw lastException;
    }

    /**
     * 判断异常是否可重试
     */
    private static boolean isRetryableException(Exception e) {
        // 连接异常可重试
        if (e instanceof java.net.ConnectException) {
            return true;
        }

        // 超时异常可重试
        if (e instanceof java.util.concurrent.TimeoutException) {
            return true;
        }

        // 服务器错误（5xx）可重试
        if (e instanceof RuntimeException) {
            String message = e.getMessage();
            if (message != null && message.contains("5")) {
                return true;
            }
        }

        // MCP协议错误通常不可重试
        if (e instanceof io.modelcontextprotocol.spec.McpError) {
            return false;
        }

        return false;
    }
}



