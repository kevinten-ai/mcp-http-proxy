# MCP HTTP Proxy Triage - 2026-06-27

## Repository

- GitHub: `kevinten-ai/mcp-http-proxy`
- Category: Java/Spring Boot HTTP-to-MCP proxy
- Public domain: none recorded in the current inventory

## Actions Taken

- Added `.gitignore` for Maven output, runtime logs, local env files, IDE files, and OS files.
- Added `AGENTS.md` with security-sensitive maintenance guidance.
- Added `.env.example` for Spring/MCP proxy runtime placeholders.
- Added `DEPLOYMENT.md` for Docker and runtime validation.

## Validation

- `git diff --check`: passed
- `mvn clean verify`: 23 tests passed; executable JAR packaged successfully with Java 25.
- `docker compose config --quiet`: passed.
- Docker image build and container health smoke: passed after replacing the unavailable OpenJDK image and correcting the context-path-aware health endpoint.

## Follow-Up

- Add targeted SSRF and allowlist regression tests before changing URL handling.
