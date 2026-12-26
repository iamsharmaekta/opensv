# OpenSV architecture

OpenSV is an open-source control plane for service virtualisation. WireMock OSS is the default execution engine. An in-memory engine proves the provider seam.

## Planes

```text
Browser
  -> Frontend (React)
    -> Backend API (Spring Boot)
      -> PostgreSQL
      -> VirtualisationEngineProvider
        -> WireMock admin API (internal network only)
        -> In-memory engine (/runtime/memory)
```

**Control plane:** OpenSV frontend, backend, PostgreSQL, authentication, catalogue, scenarios, specifications, logs, and governance.

**Execution plane:** WireMock instances, the in-memory engine, stub mappings, request matching, and the request journal.

The frontend never calls WireMock admin endpoints. The backend is the only client of `/__admin`.

## Runtime

| Service | Role | Host access |
|---------|------|-------------|
| frontend | React UI, nginx reverse proxy | `http://localhost:3000` |
| backend | Control plane API | `http://localhost:8080` |
| postgres | System of record | localhost only, port 5433 |
| wiremock | Execution engine | admin stays internal |
| wiremock-proxy | Publishes mock traffic only | `http://localhost:8089`; `/__admin` returns 404 |

## Engine abstraction

`VirtualisationEngineProvider` requires:

- engine identifier
- health check
- provision and unload of service stubs
- request journal access

Start deploys mappings for a virtual service. Stop removes them. Mapping edits on a running service are synced immediately.

## Data

PostgreSQL holds control-plane state. Flyway owns schema changes.

- V1: baseline
- V2: users, teams, projects, environments, engines, virtual services, mappings, specifications, scenarios, request logs, and audit events
- V3: local developer, Retail payments sample project, Account balance service, and a GET balance mapping
- V4: runtime and governance columns, scenarios, memory engine, OpenAPI sample, and the local admin password hash

The catalogue REST API lives under `/api/v1` and is documented at `/swagger-ui.html`.

## Security posture

- Session login with BCrypt password hashes
- Roles: VIEWER, DEVELOPER, ADMIN
- secrets come from environment variables
- WireMock admin is not published to the host
- Actuator exposes health only
- logs must not include passwords or tokens

See [ADR-003](docs/decisions/ADR-003-engine-provisioning-and-sessions.md).
