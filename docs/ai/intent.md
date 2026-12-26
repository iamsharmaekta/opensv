# OpenSV intent

Confirmed 25 December 2026.

- Outcome: A written plan for OpenSV, then Phase 1 only after confirmation: repo structure, frontend and backend scaffolding, Postgres, Docker Compose, WireMock, and health checks.
- User: The project owner first, then developers and testers who clone the repo and run it locally.
- Why now: A serious open-source service virtualisation platform, with WireMock OSS as the first engine.
- Success: A stranger can clone the repo, run `docker compose up -d --build`, and get frontend, backend, Postgres, and WireMock healthy.
- Constraint: Contribution-ready quality over speed: docs, license, health checks, and a foundation others can run.
- Out of scope: Phases 2–9, publishing or community setup this week, auth/RBAC, mapping editors, OpenAPI import, CI/CD, Kubernetes, and AI features.
