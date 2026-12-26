# OpenSV

OpenSV is an open-source service virtualisation management platform. It gives teams a control plane for creating, running, and monitoring virtual APIs without depending on downstream systems.

WireMock OSS is the default execution engine. An in-memory engine is also available behind the same provider interface.

## Current status

Phases 1–9 are implemented in this repository:

- Catalogue for projects, virtual services, and mappings
- Start and stop provision or unload engine stubs
- OpenAPI import, mapping generation, scenarios, faults, and templating
- Request logs, analytics, and an API tester
- Session login, roles, teams, environments, and audit history
- GitHub Actions, Jenkins, and Kubernetes manifests

## Quick start

Requirements:

- Docker and Docker Compose
- Optional for local development: JDK 21, Maven 3.9+, Node.js 22+

```bash
cp .env.example .env
docker compose up -d --build
```

Then open the UI at http://localhost:3000.

Stop the stack:

```bash
docker compose down
```

Remove the database volume as well:

```bash
docker compose down -v
```

## How to use OpenSV

Open the UI and use the seeded banking sample first, then create your own stubs.

### 1. Sign in

Go to [http://localhost:3000](http://localhost:3000).

- Email: `local@opensv.dev`
- Password: `opensv-local-dev`

If the stack is stopped, start it from the repo root with the Quick start commands above.

### 2. Call the sample mock

The seed data includes **Retail payments** → **Account balance**.

1. Open **Virtual Services**.
2. Click **Start** on **Account balance**.
3. Call the mock:

```bash
curl http://localhost:8089/retail/accounts/100245781/balance
```

You should get a JSON balance with `availableBalance` `1842.55`.

**Stop** unloads those stubs. After that, the same URL no longer returns the mock.

You can also send the call from **Settings → API tester** using that same URL.

### 3. Create your own virtual API

Work in this order:

1. **Projects** — create a project, for example `Payments`.
2. **Virtual Services** — create a service in that project, set a base path such as `/payments`, leave the engine as **Local WireMock**, then **Start** it.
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

Path parameters use `{name}`:

```text
/retail/accounts/{accountId}/balance
```

### 4. Other screens

| Screen | Use it to |
|---|---|
| Dashboard | Check API, Postgres, and WireMock health, plus live counts |
| API Specifications | Paste OpenAPI JSON, then generate mappings into a service |
| Scenarios | Apply a profile such as HTTP 500, latency, or connection reset to a service |
| Request Logs | See calls that hit the mock port, with search and filters |
| Environments | Manage DEV, SIT, UAT, and similar stages |
| Teams and Users | Create accounts and roles (`VIEWER`, `DEVELOPER`, `ADMIN`) |
| Settings | Run the tester, generate mappings from OpenAPI, and read the audit log |

### 5. Useful URLs

- UI: [http://localhost:3000](http://localhost:3000)
- Sign in: `local@opensv.dev` / `opensv-local-dev`
- Mock traffic: [http://localhost:8089](http://localhost:8089)
- API health: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)
- Platform status: [http://localhost:8080/api/v1/platform/status](http://localhost:8080/api/v1/platform/status)
- In-memory engine: [http://localhost:8080/runtime/memory](http://localhost:8080/runtime/memory)
- API docs: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

Point your app or tests at `http://localhost:8089` instead of the real downstream API. WireMock admin stays on the Compose network. The published mock port rejects `/__admin`.

## Local development

Start Postgres and WireMock only:

```bash
cp .env.example .env
docker compose up -d postgres wiremock
```

Backend:

```bash
export JAVA_HOME="$(/usr/libexec/java_home -v 21 2>/dev/null || echo /opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home)"
cd backend
./mvnw spring-boot:run
```

The backend expects Postgres on `localhost:5433` by default. For a local backend process, point WireMock admin at a development-only published port:

```bash
docker run --rm -p 127.0.0.1:8081:8080 wiremock/wiremock:3.13.3
export OPENSV_WIREMOCK_BASE_URL=http://localhost:8081
```

Frontend:

```bash
cd frontend
npm install
npm run dev
```

The Vite dev server proxies `/api` and `/actuator` to `http://localhost:8080`.

## Tests

```bash
export JAVA_HOME="$(/usr/libexec/java_home -v 21 2>/dev/null || echo /opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home)"
cd backend && ./mvnw test
cd ../frontend && npm test
```

Backend integration tests use Testcontainers and need Docker.

## Deployment

- Compose builds: `docker compose build`
- CI: `.github/workflows/ci.yml` and `Jenkinsfile`
- Kubernetes: `kubectl apply -f deploy/k8s/opensv.yaml` after building `opensv-backend:local` and `opensv-frontend:local`

## Production notes

- Replace every value in `.env` and the seeded local password.
- Do not publish Postgres or WireMock admin beyond the private network.
- Put TLS in front of the frontend and backend.
- Keep `OPENSV_WIREMOCK_BASE_URL` on an internal address.

## Documentation

The full documentation set is in [`docs/`](docs/README.md).

- [Getting started](docs/getting-started.md)
- [User guides](docs/README.md#tutorials-and-guides)
- [Architecture](docs/concepts/architecture.md)
- [REST API](docs/reference/rest-api.md)
- [Configuration](docs/reference/configuration.md)
- [Local development](docs/operations/local-development.md)
- [Deployment](docs/operations/deployment.md)
- [Contributing](CONTRIBUTING.md)
- [Security](SECURITY.md)
- [Code of conduct](CODE_OF_CONDUCT.md)
- [AI planning records](docs/ai/README.md)
- API docs: http://localhost:8080/swagger-ui.html when the backend is running

## License

Apache License 2.0. See [LICENSE](LICENSE).

WireMock attribution is in [NOTICE](NOTICE). WireMock OSS is Apache 2.0 licensed.
