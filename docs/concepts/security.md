# Security model

OpenSV treats the browser as a control-plane client. Engine administration stays on the private network. Sessions, roles, and environment secrets protect the catalogue and the runtime.

See also [SECURITY.md](../../SECURITY.md) and [Governance](../guides/governance.md).

## Trust boundaries

```text
Untrusted clients
  -> UI :3000 and mock traffic :8089
Trusted Compose network
  -> backend, Postgres, WireMock admin
```

Published ports bind to `127.0.0.1` in the default Compose file. WireMock itself has no host port. The mock proxy forwards application traffic and returns 404 for `/__admin`.

## Authentication

- Login is `POST /api/v1/auth/login`
- The server creates an HTTP session
- Cookie name: `OPENSVSESSION`
- Cookie flags: HTTP-only, `SameSite=Lax`
- Passwords: BCrypt
- CSRF protection is disabled; same-site cookies and CORS origin checks are the browser controls
- CORS allows the configured frontend origins and credentialed requests

Public endpoints:

- `/actuator/health`, `/actuator/health/**`, `/actuator/info`
- `/api/v1/platform/status`
- `/api/v1/auth/login`
- Swagger and OpenAPI docs
- `/runtime/memory/**`

Everything else under `/api/v1` requires a session.

## Authorisation

| Matcher | Roles |
|---|---|
| `GET /api/v1/**` | `VIEWER`, `DEVELOPER`, `ADMIN` |
| Other `/api/v1/**` | `DEVELOPER`, `ADMIN` |
| `/api/v1/users`, `/api/v1/teams` | `ADMIN` |
| Environment writes | `ADMIN` |

The API tester accepts only the published mock base URL and the in-memory runtime. That prevents the backend from being used as a general HTTP proxy.

## Secrets and local defaults

`.env.example` contains local-only values:

- Postgres password `opensv_local_dev_only`
- Seeded UI password `opensv-local-dev`

Do not commit `.env`. Replace every default before a shared deployment. Keep `OPENSV_WIREMOCK_BASE_URL` on an internal address.

## Logging and actuator

Actuator health details are hidden. Structured ECS logging can be enabled with `LOGGING_STRUCTURED_FORMAT_CONSOLE`. Application logs must not include passwords, session cookies, or API keys.

## Production checklist

- Change the seeded admin password
- Replace database credentials
- Put TLS in front of the UI and API
- Keep Postgres and WireMock admin off public networks
- Restrict who can reach ports 3000, 8080, and 8089
- Review CORS origins for the real UI host
- Use GitHub private vulnerability reporting or the process in [SECURITY.md](../../SECURITY.md)

## Related pages

- [Governance](../guides/governance.md)
- [Deployment](../operations/deployment.md)
- [ADR-001](../decisions/ADR-001-control-and-execution-planes.md)
- [ADR-003](../decisions/ADR-003-engine-provisioning-and-sessions.md)
