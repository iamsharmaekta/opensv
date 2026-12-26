# Getting started

This guide follows the same first-run sequence used by MockServer: start the server, set up a stub, call it, then inspect the request. OpenSV adds a control plane in front of that loop so stubs are stored, started, and monitored from the UI.

Sources: [MockServer getting started](https://www.mock-server.com/mock_server/getting_started.html), [WireMock getting started](https://wiremock.org/docs/getting-started/).

## Requirements

- Docker and Docker Compose
- Optional for local development without Compose: JDK 21, Maven 3.9+, Node.js 22+

## 1. Start the stack

From the repository root:

```bash
cp .env.example .env
docker compose up -d --build
```

Wait until the containers are healthy:

```bash
docker compose ps
```

You should see `frontend`, `backend`, `postgres`, `wiremock`, and `wiremock-proxy` running.

| Check | Command or URL |
|---|---|
| UI | http://localhost:3000 |
| API health | http://localhost:8080/actuator/health |
| Platform status | http://localhost:8080/api/v1/platform/status |
| Mock proxy health | `curl -i http://localhost:8089/health` |

Stop the stack with `docker compose down`. Add `-v` if you also want to remove the Postgres volume.

## 2. Sign in

Open http://localhost:3000.

- Email: `local@opensv.dev`
- Password: `opensv-local-dev`

This account is seeded for local development only. Change it before any shared deployment.

## 3. Start the sample virtual service

The seed data includes the **Retail payments** project and the **Account balance** service.

1. Open **Virtual Services**.
2. Click **Start** on **Account balance**.

Start provisions the service mappings onto the assigned engine. For the sample service that engine is Local WireMock.

## 4. Call the mock

```bash
curl http://localhost:8089/retail/accounts/100245781/balance
```

Expected body:

```json
{
  "accountId": "100245781",
  "currency": "AUD",
  "availableBalance": "1842.55",
  "ledgerBalance": "1900.00"
}
```

You can send the same call from **Settings → API tester**.

**Stop** unloads those stubs. After that, the same URL no longer returns the mock.

## 5. Inspect the request

Open **Request Logs**. The backend imports engine journals about every four seconds, so the call should appear with method, URL, status, and duration.

The dashboard counts and analytics come from live catalogue and journal data.

## 6. Create your own stub

Work in this order:

1. **Projects** — create a project, for example `Payments`.
2. **Virtual Services** — create a service, set a base path such as `/payments`, leave the engine as **Local WireMock**, then **Start** it.
3. **API Mappings** — add a mapping:
   - Method: `GET`
   - URL pattern: `/payments/status`
   - Status: `200`
   - Response body: `{"status":"ok"}`
4. Call it:

```bash
curl http://localhost:8089/payments/status
```

If the service is already running, saving a mapping deploys it immediately.

Continue with [Create a virtual API](guides/create-a-virtual-api.md) or [Stubbing and matching](guides/stubbing-and-matching.md).

## Useful URLs

- UI: http://localhost:3000
- Mock traffic: http://localhost:8089
- API health: http://localhost:8080/actuator/health
- Platform status: http://localhost:8080/api/v1/platform/status
- In-memory engine: http://localhost:8080/runtime/memory
- Swagger UI: http://localhost:8080/swagger-ui.html

## Next steps

- [Create a virtual API](guides/create-a-virtual-api.md)
- [OpenAPI and generation](guides/openapi-and-generation.md)
- [Scenarios, faults, and templating](guides/scenarios-faults-and-templating.md)
- [Local development](operations/local-development.md)
