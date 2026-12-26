# Data model

PostgreSQL is the system of record for the control plane. Flyway applies migrations. Application code does not create or alter tables at runtime.

## Entity relationships

```text
app_user 1---* project
team 1---* project
team *---* app_user          (team_membership)
project 1---* virtual_service
project 1---* api_specification
project 1---* project_permission
environment 1---* virtual_service
engine_instance 1---* virtual_service
virtualisation_engine 1---* engine_instance
virtual_service 1---* api_mapping
virtual_service 1---* request_log
```

## Tables

### Identity and access

| Table | Purpose |
|---|---|
| `app_user` | Email, display name, BCrypt hash, role |
| `team` | Named team |
| `team_membership` | User role on a team |
| `project_permission` | User role on a project |

Roles used by the API are `VIEWER`, `DEVELOPER`, and `ADMIN`. Project grants can also store values such as `OWNER`.

### Catalogue

| Table | Purpose |
|---|---|
| `project` | Name, description, owner, optional team |
| `environment` | Unique code and display name |
| `virtualisation_engine` | Engine key and display name |
| `engine_instance` | Named runtime URL and status |
| `virtual_service` | Project, environment, engine, base path, `STOPPED` or `RUNNING` |
| `api_mapping` | Request match and response for one service |

A project cannot have two services with the same name.

### Design-time and runtime records

| Table | Purpose |
|---|---|
| `api_specification` | OpenAPI document stored on a project |
| `scenario` | Reusable status, delay, fault, and body profile |
| `request_log` | Imported engine journal entries |
| `audit_event` | Who changed which control-plane resource |

`request_log.engine_request_id` is unique so the same journal entry is not imported twice.

## Mapping columns

`api_mapping` stores:

- `http_method`, `url_pattern`
- `query_parameters`, `request_headers`, `body_pattern`
- `response_status`, `response_headers`, `response_body`
- `fixed_delay_ms`, `priority`
- `fault_type`, `templating_enabled`

JSON object fields are stored as text and validated on write.

## Migrations

| Version | Contents |
|---|---|
| V1 | Baseline |
| V2 | Control-plane tables |
| V3 | Local user, environments, WireMock instance, Retail payments sample |
| V4 | Fault and templating columns, roles, permissions, memory engine, scenarios, OpenAPI sample, local password hash |

Migrations are append-only. Do not edit a version that has already been applied.

## Seed identifiers

The sample data uses stable UUIDs so local docs and tests can refer to the same rows:

| Object | Id |
|---|---|
| Local user | `10000000-0000-0000-0000-000000000001` |
| Retail payments team | `20000000-0000-0000-0000-000000000001` |
| DEV environment | `30000000-0000-0000-0000-000000000001` |
| WireMock engine | `40000000-0000-0000-0000-000000000001` |
| Local WireMock instance | `50000000-0000-0000-0000-000000000001` |
| Retail payments project | `60000000-0000-0000-0000-000000000001` |
| Account balance service | `70000000-0000-0000-0000-000000000001` |
| Balance mapping | `80000000-0000-0000-0000-000000000001` |

## Related pages

- [Architecture](../concepts/architecture.md)
- [REST API](rest-api.md)
- [Flyway migrations](../../backend/src/main/resources/db/migration/)
