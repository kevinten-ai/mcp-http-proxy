# MCP HTTP Proxy

## 项目概述

MCP客户端代理是一个企业级的Spring Boot应用，提供Model Context Protocol (MCP) 工具调用的代理转发服务。该项目实现了HTTP请求到MCP服务器的透明代理，支持多种传输方式和完整的监控体系。

## 技术栈

- **框架**: Spring Boot 3.3.0
- **JDK版本**: JDK 25
- **MCP SDK**: 官方Java MCP SDK v0.12.1
- **序列化**: Jackson
- **日志框架**: SLF4J + Logback

## 核心特性

### 架构设计
- **分层架构**: 接口层(interfaces)、领域层(domain)、基础设施层(infrastructure)
- **关注点分离**: 确保代码的可维护性和可测试性

### 代理功能
- **透明代理**: HTTP请求到MCP服务器的透明转发
- **多协议支持**: HTTP Streamable和Server-Sent Events (SSE)
- **智能客户端管理**: 连接池、缓存策略、生命周期管理

### 安全机制
- **域名白名单**: 只允许访问预定义的可信域名
- **网络安全**: 防止访问内网地址和私有IP段
- **参数验证**: 深度验证和安全检查

### 性能优化
- **异步处理**: 支持异步请求处理和连接管理
- **超时控制**: 精细的超时配置，防止资源占用
- **重试机制**: 智能重试策略，区分可重试和不可重试错误

## 快速开始

### 环境要求
- JDK 25+
- Maven 3.6+

### 构建项目
```bash
mvn clean compile
```

### 运行项目
```bash
mvn spring-boot:run
```

### 打包部署
```bash
mvn clean package
java -jar target/mcp-http-proxy-1.0.0-SNAPSHOT.jar
```

## 配置说明

项目配置文件位于 `src/main/resources/application.yml`，主要配置项包括：

- **服务器配置**: 端口、上下文路径
- **MCP代理配置**: 域名白名单、超时设置、缓存配置
- **安全配置**: 参数验证规则
- **监控配置**: 指标收集和日志级别

## API接口

### 工具调用接口

#### 调用MCP工具
```http
POST /api/v1/mcp/tools/call
Content-Type: application/json
```

**请求参数：**

| 参数 | 类型 | 必需 | 描述 |
|------|------|------|------|
| serverUrl | string | 是 | MCP服务器URL (必须是https/http) |
| toolName | string | 是 | 要调用的工具名称 |
| parameters | object | 是 | 工具参数对象 |
| transport | string | 否 | 传输协议 (http/sse), 默认为http |
| timeout | number | 否 | 超时时间(毫秒), 默认为30000 |
| headers | object | 否 | 额外的请求头 |

**请求示例：**
```json
{
  "serverUrl": "https://mcp.example.com",
  "toolName": "get_weather",
  "parameters": {
    "location": "北京",
    "unit": "celsius"
  },
  "transport": "http",
  "timeout": 30000,
  "headers": {
    "Authorization": "Bearer token123"
  }
}
```

**成功响应：**
```json
{
  "success": true,
  "data": [
    {
      "type": "text",
      "text": "北京今天的天气：晴天，温度25°C"
    }
  ],
  "requestId": "req-1234567890",
  "processingTime": 1500,
  "timestamp": "2025-11-27T15:30:00"
}
```

**错误响应：**
```json
{
  "success": false,
  "error": "工具调用失败: Connection timeout",
  "errorCode": "CONNECTION_ERROR",
  "requestId": "req-1234567890",
  "processingTime": 30000,
  "timestamp": "2025-11-27T15:30:30"
}
```

### 管理接口

#### 系统状态查询
```http
GET /api/v1/management/status
```

**响应示例：**
```json
{
  "status": "UP",
  "timestamp": 1732702200000,
  "metrics": {
    "totalCalls": 1250,
    "successfulCalls": 1180,
    "failedCalls": 70,
    "successRate": "94.40%"
  },
  "cache": {
    "size": 8,
    "maxSize": 100,
    "hitCount": 2150,
    "missCount": 180,
    "hitRate": "92.27%",
    "totalCreated": 25,
    "totalEvicted": 2
  }
}
```

#### 缓存统计
```http
GET /api/v1/management/cache/stats
```

#### 健康检查
```http
GET /api/v1/management/health
```

## 监控和运维

项目集成了Spring Boot Actuator，提供以下监控端点：

- `/actuator/health`: 健康检查
- `/actuator/info`: 应用信息
- `/actuator/metrics`: 性能指标
- `/actuator/prometheus`: Prometheus格式指标

## 项目结构

```
src/
├── main/java/com/example/mcpproxy/
│   ├── interfaces/          # 接口层 - REST API控制器
│   ├── domain/             # 领域层 - 业务逻辑和领域规则
│   └── infrastructure/     # 基础设施层 - 数据访问和外部服务集成
└── test/java/com/example/mcpproxy/
    └── ...                 # 测试代码
```

## 开发指南

### 代码规范
- 遵循分层架构原则
- 使用SOLID设计原则
- 编写完整的单元测试
- 提供清晰的代码注释

### 测试
```bash
mvn test
```

### 代码检查
```bash
mvn verify
```

## 部署和运维

### Docker部署

1. **构建镜像：**
```bash
mvn clean package
docker build -t mcp-http-proxy:latest .
```

2. **运行容器：**
```bash
docker run -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e MCP_PROXY_ALLOWED_DOMAINS=your-domain.com \
  mcp-http-proxy:latest
```

### Kubernetes部署

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: mcp-http-proxy
spec:
  replicas: 3
  selector:
    matchLabels:
      app: mcp-http-proxy
  template:
    metadata:
      labels:
        app: mcp-http-proxy
    spec:
      containers:
      - name: mcp-http-proxy
        image: mcp-http-proxy:latest
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "prod"
        - name: MCP_PROXY_ALLOWED_DOMAINS
          value: "your-domain.com"
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /management/health
            port: 8080
          initialDelaySeconds: 60
          periodSeconds: 30
        readinessProbe:
          httpGet:
            path: /management/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
```

### 环境变量配置

| 环境变量 | 默认值 | 描述 |
|----------|--------|------|
| `SPRING_PROFILES_ACTIVE` | dev | 激活的Spring配置文件 |
| `MCP_PROXY_ALLOWED_DOMAINS` | localhost,*.example.com | 允许访问的域名白名单 |
| `MCP_PROXY_CONNECTION_TIMEOUT` | 10000 | 连接超时时间(毫秒) |
| `MCP_PROXY_REQUEST_TIMEOUT` | 30000 | 请求超时时间(毫秒) |
| `MCP_PROXY_CLIENT_CACHE_MAX_SIZE` | 100 | 客户端缓存最大大小 |
| `MCP_PROXY_SECURITY_MAX_PARAMETER_DEPTH` | 10 | 最大参数嵌套深度 |
| `MCP_PROXY_SECURITY_MAX_PARAMETER_SIZE` | 1048576 | 最大参数大小(字节) |

### 监控告警

项目集成了Prometheus指标，可以配置以下告警规则：

```yaml
groups:
- name: mcp-proxy-alerts
  rules:
  - alert: HighErrorRate
    expr: rate(mcp_tool_calls_error_total[5m]) / rate(mcp_tool_calls_total[5m]) > 0.1
    for: 5m
    labels:
      severity: warning
    annotations:
      summary: "MCP代理错误率过高"

  - alert: LowCacheHitRate
    expr: mcp_client_cache_hit_rate < 0.8
    for: 10m
    labels:
      severity: warning
    annotations:
      summary: "MCP客户端缓存命中率过低"
```

## 故障排除

### 常见问题

1. **连接超时**
   - 检查MCP服务器是否可访问
   - 验证域名是否在白名单中
   - 调整超时配置

2. **缓存性能问题**
   - 监控缓存命中率
   - 调整缓存大小配置
   - 检查内存使用情况

3. **参数验证失败**
   - 检查参数格式是否正确
   - 验证参数大小是否超过限制
   - 查看嵌套深度是否过深

### 日志分析

项目使用结构化日志，关键日志模式：

- **工具调用**: `开始处理工具调用请求: requestId={}, serverUrl={}, toolName={}`
- **成功调用**: `工具调用成功完成: requestId={}, processingTime={}ms`
- **调用失败**: `工具调用失败: requestId={}, processingTime={}ms, errorCode={}`
- **安全警告**: `拒绝访问未授权的服务器: {}`

## 贡献指南

1. Fork项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建Pull Request

## 许可证

本项目采用MIT许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。