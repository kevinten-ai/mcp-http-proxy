package com.example.mcpproxy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * MCP客户端代理服务 - Spring Boot主应用类
 *
 * 这是一个企业级的Spring Boot应用，提供Model Context Protocol (MCP) 工具调用的代理转发服务。
 * 支持多种传输方式和完整的监控体系。
 */
@SpringBootApplication
public class McpHttpProxyApplication {

    public static void main(String[] args) {
        SpringApplication.run(McpHttpProxyApplication.class, args);
    }
}



