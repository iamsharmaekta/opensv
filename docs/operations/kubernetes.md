# Kubernetes

`deploy/k8s/opensv.yaml` installs a single-namespace OpenSV stack: Postgres, WireMock, backend, and frontend.

This is a starting manifest for a cluster lab. It uses local image names, an `emptyDir` Postgres volume, and a placeholder database password.

## Build images

```bash
docker build -t opensv-backend:local ./backend
docker build -t opensv-frontend:local ./frontend
```

Load those images into the cluster runtime you are using, for example kind or minikube.

## Apply

Edit the Secret in `deploy/k8s/opensv.yaml` and replace `change-me` before any shared cluster.

```bash
kubectl apply -f deploy/k8s/opensv.yaml
kubectl -n opensv get pods
```

## What the manifest creates

| Object | Role |
|---|---|
| Namespace `opensv` | Isolates the stack |
| Secret `opensv-db` | Database name, user, and password |
| Postgres Deployment and Service | System of record on port 5432 |
| WireMock Deployment and Service | Engine on container port 8080, Service port 8089 |
| Backend Deployment and Service | API on port 8080 |
| Frontend Deployment and NodePort Service | UI on port 80 |

Backend environment:

- `SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/opensv`
- Credentials from `opensv-db`
- `OPENSV_WIREMOCK_BASE_URL=http://wiremock:8080`
- `OPENSV_MOCK_PUBLIC_BASE_URL=http://localhost:8089`

The frontend Service is `NodePort`. Reach it with the node port assigned by the cluster.

## Gaps to close before production

- Persistent volume for Postgres
- Real image registry and tags
- Ingress and TLS for the UI and API
- A mock ingress or dedicated Service for client traffic
- Non-placeholder secrets
- Resource requests, probes, and replica counts
- Network policy that keeps WireMock admin inside the namespace

## Related pages

- [Deployment](deployment.md)
- [Security model](../concepts/security.md)
- [Manifest](../../deploy/k8s/opensv.yaml)
