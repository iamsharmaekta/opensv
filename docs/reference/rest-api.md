# REST API

The control plane API is served under `/api/v1`. Interactive docs are at http://localhost:8080/swagger-ui.html when the backend is running. The OpenAPI document is at http://localhost:8080/api-docs.

Send the session cookie with browser or `curl` calls after login. Use `Content-Type: application/json` for write requests.

## Authentication

| Method | Path | Auth | Purpose |
|---|---|---|---|
| POST | `/api/v1/auth/login` | Public | Create a session |
| POST | `/api/v1/auth/logout` | Session | End the session |
| GET | `/api/v1/auth/me` | Session | Current user |

Login body:

```json
{"email":"local@opensv.dev","password":"opensv-local-dev"}
```

Example:

```bash
curl -c cookies.txt -H 'Content-Type: application/json' \
  -d '{"email":"local@opensv.dev","password":"opensv-local-dev"}' \
  http://localhost:8080/api/v1/auth/login
```

## Platform

| Method | Path | Auth | Purpose |
|---|---|---|---|
| GET | `/api/v1/platform/status` | Public | API, database, and engine health |
| GET | `/api/v1/platform/summary` | Session | Catalogue counts |

## Catalogue

| Method | Path | Role | Purpose |
|---|---|---|---|
| GET | `/api/v1/projects` | Viewer+ | List or search projects |
| POST | `/api/v1/projects` | Developer+ | Create a project |
| GET | `/api/v1/projects/{id}` | Viewer+ | Get a project |
| PUT | `/api/v1/projects/{id}` | Developer+ | Update a project |
| DELETE | `/api/v1/projects/{id}` | Developer+ | Delete a project |
| GET | `/api/v1/environments` | Viewer+ | List environments |
| GET | `/api/v1/engine-instances` | Viewer+ | List engine instances |
| GET | `/api/v1/services` | Viewer+ | List services |
| POST | `/api/v1/services` | Developer+ | Create a service |
| GET | `/api/v1/services/{id}` | Viewer+ | Get a service |
| PUT | `/api/v1/services/{id}` | Developer+ | Update a service |
| DELETE | `/api/v1/services/{id}` | Developer+ | Delete a service |
| POST | `/api/v1/services/{id}/start` | Developer+ | Provision stubs and mark `RUNNING` |
| POST | `/api/v1/services/{id}/stop` | Developer+ | Unload stubs and mark `STOPPED` |
| GET | `/api/v1/mappings` | Viewer+ | List mappings, optional `serviceId` |
| POST | `/api/v1/services/{serviceId}/mappings` | Developer+ | Create a mapping |
| GET | `/api/v1/mappings/{id}` | Viewer+ | Get a mapping |
| PUT | `/api/v1/mappings/{id}` | Developer+ | Update a mapping |
| DELETE | `/api/v1/mappings/{id}` | Developer+ | Delete a mapping |
| GET | `/api/v1/services/{serviceId}/mappings/export` | Viewer+ | Export mappings |
| POST | `/api/v1/services/{serviceId}/mappings/import` | Developer+ | Import mappings |

Mapping write body fields: `httpMethod`, `urlPattern`, `queryParameters`, `requestHeaders`, `bodyPattern`, `responseStatus`, `responseHeaders`, `responseBody`, `fixedDelayMs`, `priority`, `faultType`, `templatingEnabled`.

## Operations

| Method | Path | Role | Purpose |
|---|---|---|---|
| GET | `/api/v1/scenarios` | Viewer+ | List scenarios |
| POST | `/api/v1/scenarios/{id}/apply` | Developer+ | Apply a scenario to `{ "serviceId": "..." }` |
| GET | `/api/v1/specifications` | Viewer+ | List specifications |
| POST | `/api/v1/specifications` | Developer+ | Store OpenAPI JSON |
| POST | `/api/v1/specifications/{id}/generate` | Developer+ | Generate mappings into `{ "serviceId": "..." }` |
| GET | `/api/v1/requests` | Viewer+ | Request logs; optional `serviceId` and `q` |
| GET | `/api/v1/analytics` | Viewer+ | Volume, errors, duration, status counts |
| POST | `/api/v1/tester` | Developer+ | Call an allowed mock URL |
| POST | `/api/v1/ai/mappings` | Developer+ | Draft mappings from OpenAPI JSON |
| POST | `/api/v1/ai/scenarios` | Developer+ | Return the scenario catalogue |
| GET | `/api/v1/audit` | Viewer+ | Latest 100 audit events |

## Governance

| Method | Path | Role | Purpose |
|---|---|---|---|
| GET | `/api/v1/projects/{id}/permissions` | Viewer+ | List project grants |
| POST | `/api/v1/projects/{id}/permissions` | Developer+ | Grant or update a project role |
| GET | `/api/v1/teams` | Admin | List teams |
| POST | `/api/v1/teams` | Admin | Create a team |
| GET | `/api/v1/users` | Admin | List users |
| POST | `/api/v1/users` | Admin | Create a user |
| POST | `/api/v1/environments` | Admin | Create an environment |
| PUT | `/api/v1/environments/{id}` | Admin | Update an environment |
| DELETE | `/api/v1/environments/{id}` | Admin | Delete an environment |

## Runtime

| Method | Path | Auth | Purpose |
|---|---|---|---|
| ANY | `/runtime/memory/**` | Public | In-memory engine traffic |

## Errors

| Status | Body | Meaning |
|---|---|---|
| 400 | Problem detail | Validation, bad request, or invalid login |
| 401 | `{"detail":"Authentication required"}` | No session |
| 403 | `{"detail":"Insufficient permission"}` | Role too low |
| 404 | Problem detail | Unknown resource |
| 409 | Problem detail | Catalogue conflict, such as a duplicate name |
| 502 | Problem detail | Engine unavailable |

## Related pages

- [Governance](../guides/governance.md)
- [Data model](data-model.md)
- [Ports and URLs](ports-and-urls.md)
