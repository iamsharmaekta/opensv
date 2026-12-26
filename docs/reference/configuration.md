# Configuration

OpenSV reads secrets and runtime addresses from environment variables. Copy `.env.example` to `.env` before Compose. Spring Boot also accepts the same names when the backend runs on the host.

## Compose variables

| Variable | Default | Purpose |
|---|---|---|
| `COMPOSE_PROJECT_NAME` | `opensv` | Compose project name |
| `POSTGRES_DB` | `opensv` | Database name |
| `POSTGRES_USER` | `opensv` | Database user |
| `POSTGRES_PASSWORD` | `opensv_local_dev_only` | Database password |
| `POSTGRES_PORT` | `5433` | Host port for Postgres |
| `BACKEND_PORT` | `8080` | Host port for the API |
| `FRONTEND_PORT` | `3000` | Host port for the UI |
| `WIREMOCK_PORT` | `8089` | Host port for mock traffic |
| `OPENSV_WIREMOCK_BASE_URL` | `http://wiremock:8080` | WireMock admin URL used by the backend |
| `OPENSV_MOCK_PUBLIC_BASE_URL` | `http://localhost:8089` | Public mock URL shown to testers and rewritten by the API tester |
| `OPENSV_AI_BASE_URL` | empty | Optional OpenAI-compatible base URL |
| `OPENSV_AI_API_KEY` | empty | Optional API key for that endpoint |

## Backend Spring properties

| Property | Environment variable | Default |
|---|---|---|
| `spring.datasource.url` | `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5433/opensv` |
| `spring.datasource.username` | `SPRING_DATASOURCE_USERNAME` | `opensv` |
| `spring.datasource.password` | `SPRING_DATASOURCE_PASSWORD` | `opensv_local_dev_only` |
| `server.port` | `SERVER_PORT` | `8080` |
| `opensv.cors.allowed-origins` | `OPENSV_CORS_ALLOWED_ORIGINS` | localhost and 127.0.0.1 on 5173 and 3000 |
| `opensv.wiremock.base-url` | `OPENSV_WIREMOCK_BASE_URL` | `http://localhost:8080` |
| `opensv.mock.public-base-url` | `OPENSV_MOCK_PUBLIC_BASE_URL` | `http://localhost:8089` |
| `opensv.ai.base-url` | `OPENSV_AI_BASE_URL` | empty |
| `opensv.ai.api-key` | `OPENSV_AI_API_KEY` | empty |
| `opensv.ai.model` | `OPENSV_AI_MODEL` | `gpt-4o-mini` |
| `logging.structured.format.console` | `LOGGING_STRUCTURED_FORMAT_CONSOLE` | empty; Compose sets `ecs` |

WireMock timeouts default to a 2 second connect timeout and a 3 second read timeout.

## Session cookie

| Setting | Value |
|---|---|
| Name | `OPENSVSESSION` |
| HTTP-only | true |
| SameSite | Lax |

## Healthchecks

Compose healthchecks use `127.0.0.1` so they do not resolve `localhost` to IPv6 inside the containers.

| Service | Check |
|---|---|
| postgres | `pg_isready` |
| wiremock | `GET /__admin/mappings` on the internal network |
| wiremock-proxy | `GET /health` |
| backend | `GET /actuator/health` |
| frontend | `GET /` |

## Local backend versus Compose

A backend process on the host expects Postgres on `localhost:5433`. Point WireMock admin at a development-only published port, for example:

```bash
docker run --rm -p 127.0.0.1:8081:8080 wiremock/wiremock:3.13.3
export OPENSV_WIREMOCK_BASE_URL=http://localhost:8081
```

Do not publish WireMock admin in a shared environment.

## Related pages

- [Local development](../operations/local-development.md)
- [Ports and URLs](ports-and-urls.md)
- [`.env.example`](../../.env.example)
