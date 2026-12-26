# Local development

Use Compose for a full stack. Use host processes when you are changing the backend or frontend and want a faster edit loop.

## Full stack

```bash
cp .env.example .env
docker compose up -d --build
```

Confirm health, then follow [Getting started](../getting-started.md).

Rebuild one service after a code change:

```bash
docker compose up -d --build backend
docker compose up -d --build frontend
```

## Backend and frontend on the host

Start Postgres and WireMock only:

```bash
cp .env.example .env
docker compose up -d postgres wiremock
```

The Compose WireMock service does not publish admin to the host. For a local backend process, run a development-only WireMock with admin on localhost:

```bash
docker run --rm -p 127.0.0.1:8081:8080 wiremock/wiremock:3.13.3 --global-response-templating --disable-banner
```

Backend:

```bash
export JAVA_HOME="$(/usr/libexec/java_home -v 21 2>/dev/null || echo /opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home)"
export OPENSV_WIREMOCK_BASE_URL=http://localhost:8081
cd backend
./mvnw spring-boot:run
```

The backend expects Postgres on `localhost:5433` by default.

Frontend:

```bash
cd frontend
npm install
npm run dev
```

The Vite dev server proxies `/api` and `/actuator` to `http://localhost:8080`. Open http://localhost:5173.

If you also start `wiremock-proxy` from Compose, mock traffic is still on http://localhost:8089. Without the proxy, a host-published development WireMock answers on the port you chose, and the API tester allow-list still expects the public mock URL or the in-memory engine.

## Tests

```bash
export JAVA_HOME="$(/usr/libexec/java_home -v 21 2>/dev/null || echo /opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home)"
cd backend && ./mvnw test
cd ../frontend && npm test
```

Backend integration tests use Testcontainers and need Docker. Catalogue and runtime tests start WireMock containers. Frontend tests use Vitest.

Frontend production build:

```bash
cd frontend
npm run build
```

## Useful checks

```bash
curl -s http://localhost:8080/actuator/health
curl -s http://localhost:8080/api/v1/platform/status
curl -i http://localhost:8089/health
curl -i http://localhost:8089/__admin
```

`/__admin` on port 8089 should return 404.

## Related pages

- [Configuration](../reference/configuration.md)
- [CI](ci.md)
- [Contributing](../../CONTRIBUTING.md)
