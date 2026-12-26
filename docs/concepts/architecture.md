# Architecture

OpenSV is a control plane for service virtualisation. WireMock OSS is the default execution engine. An in-memory engine proves that the provider interface is not WireMock-only.

This split matches how MockServer describes a mock server that can also proxy and verify, and how WireMock separates stub configuration from request serving. OpenSV keeps management, persistence, and governance in its own process, and keeps request matching on the engine.

Sources: [WireMock documentation](https://wiremock.org/docs/), [MockServer contributing and architecture notes](https://www.mock-server.com/contributing.html), [ADR-001](../decisions/ADR-001-control-and-execution-planes.md).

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

**Control plane:** frontend, backend, PostgreSQL, authentication, catalogue, scenarios, specifications, logs, and governance.

**Execution plane:** WireMock instances, the in-memory engine, stub mappings, request matching, and the request journal.

The frontend never calls WireMock admin endpoints. The backend is the only client of `/__admin`.

## Runtime services

| Service | Role | Host access |
|---|---|---|
| frontend | React UI and nginx reverse proxy | http://localhost:3000 |
| backend | Control plane API | http://localhost:8080 |
| postgres | System of record | localhost only, port 5433 |
| wiremock | Execution engine | Admin stays internal |
| wiremock-proxy | Publishes mock traffic only | http://localhost:8089; `/__admin` returns 404 |

Postgres is published on 5433 so it can sit beside other local databases that already use 5432.

## Request paths

### Manage a virtual service

1. The browser calls `/api/v1` through the frontend origin.
2. Spring Security checks the session and role.
3. Catalogue services write PostgreSQL.
4. If the service is running, `RuntimeService` asks the assigned `VirtualisationEngineProvider` to provision or unload stubs.

### Call a mock

1. The client calls `http://localhost:8089/...`.
2. `wiremock-proxy` forwards the request to WireMock and rejects `/__admin`.
3. WireMock matches a provisioned stub and returns the configured response, delay, or fault.
4. `JournalSyncService` later copies the WireMock journal into `request_log`.

### Call the in-memory engine

1. The client calls `http://localhost:8080/runtime/memory/...`.
2. `MemoryMockController` matches method and path against in-memory stubs.
3. The response comes from the backend process.

## Engine abstraction

`VirtualisationEngineProvider` requires:

- Engine identifier
- Health check
- Provision and unload of service stubs
- Request journal access

`EngineRegistry` selects the provider for an engine instance. Start deploys mappings for a virtual service. Stop removes them. Mapping edits on a running service are synced immediately.

See [Engines](engines.md).

## Data

PostgreSQL holds control-plane state. Flyway owns schema changes. Hibernate `ddl-auto` is `none`.

- V1: baseline
- V2: users, teams, projects, environments, engines, virtual services, mappings, specifications, scenarios, request logs, and audit events
- V3: local developer, Retail payments sample project, Account balance service, and a GET balance mapping
- V4: runtime and governance columns, scenarios, memory engine, OpenAPI sample, and the local admin password hash

The catalogue REST API lives under `/api/v1` and is documented at `/swagger-ui.html`.

See [Data model](../reference/data-model.md).

## Frontend

The UI is a React, TypeScript, and Vite application. After login it shows:

- Dashboard
- Projects
- Virtual Services and service details
- API Mappings
- API Specifications
- Scenarios
- Request Logs
- Environments
- Teams and Users
- Settings

The Compose frontend serves the built UI and proxies API calls to the backend. The Vite dev server proxies `/api` and `/actuator` to `http://localhost:8080`.

## Security posture

- Session login with BCrypt password hashes
- Roles: `VIEWER`, `DEVELOPER`, `ADMIN`
- Secrets come from environment variables
- WireMock admin is not published to the host
- Actuator exposes health and info
- Logs must not include passwords or tokens

See [Security model](security.md) and [ADR-003](../decisions/ADR-003-engine-provisioning-and-sessions.md).

## Design history

- [ADR-001](../decisions/ADR-001-control-and-execution-planes.md): keep the control plane separate from WireMock
- [ADR-002](../decisions/ADR-002-catalogue-before-engine-provisioning.md): persist the catalogue before provisioning stubs
- [ADR-003](../decisions/ADR-003-engine-provisioning-and-sessions.md): provision engines on start and authenticate with sessions
