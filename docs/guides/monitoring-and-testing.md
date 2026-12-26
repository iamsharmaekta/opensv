# Monitoring and testing

After a mock is running, you need to call it, see what arrived, and check whether the platform is healthy. MockServer treats verification as a first-class step. OpenSV imports engine journals into request logs and exposes analytics from that stored traffic.

Source: [MockServer getting started](https://www.mock-server.com/mock_server/getting_started.html) steps for running scenarios and verifying requests.

## Dashboard

The dashboard shows:

- API, PostgreSQL, and WireMock health from `/api/v1/platform/status`
- Live catalogue counts: projects, virtual services, running services, and mappings

Those numbers come from the backend. They are not static placeholders.

## Request logs

**Request Logs** reads `/api/v1/requests`. The backend first syncs engine journals, then returns stored rows.

You can:

- Filter by virtual service
- Search by free text
- Watch the page refresh about every four seconds

Each row includes method, URL, status, duration, and the related service when OpenSV can match the call.

Journal import runs on a four-second schedule and again when logs or analytics are requested. A call can take a few seconds to appear.

## Analytics

The request logs page also shows:

- Request volume
- Error count, where status is 400 or higher
- Average duration
- Counts by status

`GET /api/v1/analytics` returns the same figures plus the registered engine identifiers.

## API tester

**Settings → API tester** sends a request through the backend. Allowed targets are:

- The published mock base URL, including `http://localhost:8089` and `http://127.0.0.1:8089`
- The in-memory engine at `http://localhost:8080/runtime/memory` or `http://127.0.0.1:8080/runtime/memory`

Any other URL is rejected. That keeps the tester from becoming an open proxy.

When the tester receives a public mock URL, the backend rewrites it to the internal WireMock base URL. The backend container cannot reach host port 8089, so this rewrite is required for Compose.

The tester returns status, body, and duration. HTTP 4xx and 5xx from the mock are returned as results.

## Direct calls

Applications and automated tests should call the published mock port:

```bash
curl -i http://localhost:8089/retail/accounts/100245781/balance
```

In-memory services:

```bash
curl -i http://localhost:8080/runtime/memory/memory/ping
```

Use the exact path from the mapping. The in-memory controller strips the `/runtime/memory` prefix before matching.

## Health endpoints

| Endpoint | Purpose |
|---|---|
| `GET /actuator/health` | Backend liveness |
| `GET /api/v1/platform/status` | Combined API, database, and engine health |
| `GET http://localhost:8089/health` | Mock proxy health |
| `GET http://localhost:8089/__admin` | Returns 404 by design |

## Related guides

- [Getting started](../getting-started.md)
- [Create a virtual API](create-a-virtual-api.md)
- [Ports and URLs](../reference/ports-and-urls.md)
