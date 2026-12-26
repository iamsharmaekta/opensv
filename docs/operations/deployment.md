# Deployment

OpenSV ships as a Compose stack for local and small shared environments, container images for CI, and Kubernetes manifests for cluster installs.

## Compose

```bash
cp .env.example .env
docker compose up -d --build
```

Build images without starting:

```bash
docker compose build
```

Images:

- `backend/Dockerfile` builds the Spring Boot API on Java 21
- `frontend/Dockerfile` builds the Vite app and serves it with nginx

The frontend container proxies API traffic to the backend. Mock traffic stays on the WireMock proxy.

## Shared environment checklist

- Replace every value in `.env`
- Change the seeded `local@opensv.dev` password
- Keep Postgres on a private network
- Keep WireMock admin unpublished
- Publish mock traffic only to the clients that need it
- Put TLS in front of the UI and API
- Set `OPENSV_CORS_ALLOWED_ORIGINS` to the real UI origin
- Keep `OPENSV_WIREMOCK_BASE_URL` on an internal address
- Set `OPENSV_MOCK_PUBLIC_BASE_URL` to the URL clients actually call

## Health

A deployment is ready when:

- Backend `/actuator/health` is up
- `/api/v1/platform/status` reports healthy dependencies
- The mock proxy `/health` returns 200
- `/__admin` on the mock port returns 404

## Backup

Postgres holds the catalogue, users, specifications, logs, and audit history. Back up the `postgres_data` volume or the managed database. Engine stubs are rebuilt from the catalogue when a service is started.

## Related pages

- [Kubernetes](kubernetes.md)
- [CI](ci.md)
- [Security model](../concepts/security.md)
- [Configuration](../reference/configuration.md)
