# CI

OpenSV runs the same verification in GitHub Actions and Jenkins: backend tests, frontend tests and build, then Compose image builds.

## GitHub Actions

Workflow: [`.github/workflows/ci.yml`](../../.github/workflows/ci.yml)

Triggers: pushes to `main` and pull requests.

| Job | What it does |
|---|---|
| backend | Java 21, `./mvnw -B test` |
| frontend | Node.js 22, `npm ci`, `npm test`, `npm run build` |
| images | After both test jobs, `docker compose build` |

Backend tests need Docker because they use Testcontainers.

## Jenkins

Pipeline: [`Jenkinsfile`](../../Jenkinsfile)

Stages:

1. Backend tests
2. Frontend tests and build
3. `docker compose build`

The agent needs JDK 21, Node.js 22, Maven wrapper support, and Docker.

## Local equivalent

```bash
export JAVA_HOME="$(/usr/libexec/java_home -v 21 2>/dev/null || echo /opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home)"
cd backend && ./mvnw -B test
cd ../frontend && npm ci && npm test && npm run build
docker compose build
```

## What CI does not do

- It does not push images to a registry
- It does not deploy Compose or Kubernetes
- It does not run Playwright against a live stack

Add those steps when a target environment exists.

## Related pages

- [Local development](local-development.md)
- [Deployment](deployment.md)
