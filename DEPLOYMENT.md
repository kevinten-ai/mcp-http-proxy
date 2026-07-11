# MCP HTTP Proxy Deployment Notes

## Current Status

- Runtime: Java 25 + Spring Boot
- Container files: `Dockerfile`, `docker-compose.yml`
- Default API root: `/api/v1`
- Management endpoints: `/api/v1/management/health`, `/api/v1/management/status`, `/actuator/prometheus`

## Local Validation

```bash
mvn test
mvn clean package
docker compose config
```

## Docker Run

```bash
docker build -t mcp-http-proxy:local .
docker run --rm -p 8080:8080 \
  -e MCP_PROXY_ALLOWED_DOMAINS=localhost,*.example.com \
  mcp-http-proxy:local
```

## Deployment Checklist

- Set `MCP_PROXY_ALLOWED_DOMAINS` to the exact trusted MCP hosts for the environment.
- Confirm private-network and unsupported-protocol blocking still works before exposing the service.
- Keep request timeout and parameter size limits aligned with upstream MCP server behavior.
- Verify `/api/v1/management/health` after startup.
- Export Prometheus metrics only on trusted networks.
