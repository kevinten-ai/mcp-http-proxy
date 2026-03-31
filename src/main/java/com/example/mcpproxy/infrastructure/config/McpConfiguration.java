package com.example.mcpproxy.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * MCP配置属性类
 *
 * 绑定application.yml中的mcp配置项
 */
@Component
@ConfigurationProperties(prefix = "mcp")
public class McpConfiguration {

    /**
     * 代理配置
     */
    private Proxy proxy = new Proxy();

    public Proxy getProxy() {
        return proxy;
    }

    public void setProxy(Proxy proxy) {
        this.proxy = proxy;
    }

    public Security getSecurity() {
        return proxy.getSecurity();
    }

    /**
     * 代理配置类
     */
    public static class Proxy {
        /**
         * 允许的域名白名单
         */
        private List<String> allowedDomains = List.of("localhost", "*.example.com");

        /**
         * 连接超时配置 (毫秒)
         */
        private long connectionTimeout = 10000;

        /**
         * 请求超时配置 (毫秒)
         */
        private long requestTimeout = 30000;

        /**
         * 客户端缓存配置
         */
        private ClientCache clientCache = new ClientCache();

        /**
         * 重试配置
         */
        private Retry retry = new Retry();

        /**
         * 安全配置
         */
        private Security security = new Security();

        // Getters and Setters
        public List<String> getAllowedDomains() {
            return allowedDomains;
        }

        public void setAllowedDomains(List<String> allowedDomains) {
            this.allowedDomains = allowedDomains;
        }

        public long getConnectionTimeout() {
            return connectionTimeout;
        }

        public void setConnectionTimeout(long connectionTimeout) {
            this.connectionTimeout = connectionTimeout;
        }

        public long getRequestTimeout() {
            return requestTimeout;
        }

        public void setRequestTimeout(long requestTimeout) {
            this.requestTimeout = requestTimeout;
        }

        public ClientCache getClientCache() {
            return clientCache;
        }

        public void setClientCache(ClientCache clientCache) {
            this.clientCache = clientCache;
        }

        public Retry getRetry() {
            return retry;
        }

        public void setRetry(Retry retry) {
            this.retry = retry;
        }

        public Security getSecurity() {
            return security;
        }

        public void setSecurity(Security security) {
            this.security = security;
        }
    }

    /**
     * 客户端缓存配置类
     */
    public static class ClientCache {
        /**
         * 缓存最大大小
         */
        private int maxSize = 100;

        /**
         * 访问后过期时间 (分钟)
         */
        private int expireAfterAccess = 30;

        // Getters and Setters
        public int getMaxSize() {
            return maxSize;
        }

        public void setMaxSize(int maxSize) {
            this.maxSize = maxSize;
        }

        public int getExpireAfterAccess() {
            return expireAfterAccess;
        }

        public void setExpireAfterAccess(int expireAfterAccess) {
            this.expireAfterAccess = expireAfterAccess;
        }
    }

    /**
     * 重试配置类
     */
    public static class Retry {
        /**
         * 最大重试次数
         */
        private int maxAttempts = 3;

        /**
         * 重试间隔倍数
         */
        private double backoffMultiplier = 2.0;

        // Getters and Setters
        public int getMaxAttempts() {
            return maxAttempts;
        }

        public void setMaxAttempts(int maxAttempts) {
            this.maxAttempts = maxAttempts;
        }

        public double getBackoffMultiplier() {
            return backoffMultiplier;
        }

        public void setBackoffMultiplier(double backoffMultiplier) {
            this.backoffMultiplier = backoffMultiplier;
        }
    }

    /**
     * 安全配置类
     */
    public static class Security {
        /**
         * 最大参数深度
         */
        private int maxParameterDepth = 10;

        /**
         * 最大参数大小 (字节)
         */
        private int maxParameterSize = 1048576; // 1MB

        // Getters and Setters
        public int getMaxParameterDepth() {
            return maxParameterDepth;
        }

        public void setMaxParameterDepth(int maxParameterDepth) {
            this.maxParameterDepth = maxParameterDepth;
        }

        public int getMaxParameterSize() {
            return maxParameterSize;
        }

        public void setMaxParameterSize(int maxParameterSize) {
            this.maxParameterSize = maxParameterSize;
        }
    }
}



