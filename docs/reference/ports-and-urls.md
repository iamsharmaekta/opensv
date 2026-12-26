# Ports and URLs

Default Compose publishes every host port on `127.0.0.1`.

## Host ports

| Port | Variable | Service | Purpose |
|---|---|---|---|
| 3000 | `FRONTEND_PORT` | frontend | UI |
| 8080 | `BACKEND_PORT` | backend | Control plane API, Swagger, in-memory engine |
| 5433 | `POSTGRES_PORT` | postgres | Local database access |
| 8089 | `WIREMOCK_PORT` | wiremock-proxy | Published mock traffic |

Inside Compose, Postgres listens on 5432 and WireMock listens on 8080. Those container ports are not the host ports.

## UI routes

| Path | Screen |
|---|---|
| `/` | Dashboard |
| `/projects` | Projects |
| `/services` | Virtual services |
| `/services/:serviceId` | Service details |
| `/mappings` | API mappings |
| `/specifications` | API specifications |
| `/scenarios` | Scenarios |
| `/requests` | Request logs |
| `/environments` | Environments |
| `/teams` | Teams and users |
| `/settings` | Tester, OpenAPI draft generation, audit log |

## Control plane URLs

| URL | Auth | Purpose |
|---|---|---|
| http://localhost:8080/actuator/health | Public | Backend health |
| http://localhost:8080/api/v1/platform/status | Public | Combined platform health |
| http://localhost:8080/api/v1/auth/login | Public | Create a session |
| http://localhost:8080/swagger-ui.html | Public | Interactive API docs |
| http://localhost:8080/api-docs | Public | OpenAPI document |
| http://localhost:8080/runtime/memory | Public | In-memory mock traffic |

## Mock URLs

| URL | Purpose |
|---|---|
| http://localhost:8089/health | Proxy health |
| http://localhost:8089/retail/accounts/100245781/balance | Seeded sample after the service is started |
| http://localhost:8089/__admin | 404. Admin is not published |

## Local development URLs

When the frontend runs with Vite instead of Compose:

- UI: http://localhost:5173
- API proxy: `/api` and `/actuator` to http://localhost:8080

CORS allows `localhost` and `127.0.0.1` on ports 3000 and 5173.

## Related pages

- [Configuration](configuration.md)
- [REST API](rest-api.md)
- [Getting started](../getting-started.md)
