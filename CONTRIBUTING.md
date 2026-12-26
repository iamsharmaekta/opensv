# Contributing to OpenSV

Thanks for helping build OpenSV.

## Before you start

1. Read the [documentation home](docs/README.md) and [architecture](docs/concepts/architecture.md).
2. Copy `.env.example` to `.env`.
3. Run `docker compose up -d --build` and confirm the UI loads.
4. Follow [local development](docs/operations/local-development.md) if you are changing the backend or frontend on the host.

## Development workflow

1. Fork the repository and create a branch from `main`.
2. Keep changes focused. Phase boundaries in the README still apply.
3. Add or update tests for behaviour you change.
4. Run backend and frontend tests before opening a pull request.
5. Update `docs/` when behaviour, configuration, or architecture changes.

## Pull requests

- Describe the problem and the change.
- Include the commands you ran to verify it.
- Do not commit secrets, `.env`, or real credentials.
- Keep WireMock admin APIs behind the backend.

## Code style

- Java 21 and Spring Boot conventions in `backend/`.
- TypeScript, React, and the existing UI primitives in `frontend/`.
- Flyway migrations are append-only. Do not edit applied versions.

## Reporting bugs

Open an issue with reproduction steps, expected behaviour, and logs with secrets removed.
