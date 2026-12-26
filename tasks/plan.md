# Implementation Plan: OpenSV Phases 3–9

## Overview

Phases 1 and 2 delivered the foundation and catalogue. Phases 3–9 make OpenSV a working virtualisation platform: WireMock provisioning, complete UI, OpenAPI and scenarios, monitoring, security, CI/CD, and advanced deployment features.

## Architecture Decisions

- Start and stop provision and remove WireMock stubs through `VirtualisationEngineProvider`.
- The browser never calls WireMock admin. The backend owns mapping lifecycle and journal import.
- Authentication uses server sessions and BCrypt. Local Compose seeds `local@opensv.dev`.
- A second in-memory engine proves the provider seam without replacing WireMock as the default.
- AI generation works offline from OpenAPI and templates. An optional OpenAI-compatible endpoint can refine drafts.

## Task List

### Phase 3: WireMock integration
- [x] Extend the engine provider with provision, unload, and journal access
- [x] Start/stop and mapping edits sync stubs on the assigned instance
- [x] Import the WireMock request journal into `request_log`
- [x] Scenario catalogue and apply-to-service flow

### Phase 4: Frontend
- [x] Service details, mapping editor, and live remaining navigation pages

### Phase 5: Advanced API management
- [x] OpenAPI import, mapping generation, templating, faults, API tester

### Phase 6: Monitoring
- [x] Request logs, metrics, error analytics, search and filtering

### Phase 7: Security and governance
- [x] Login, RBAC, teams, project permissions, audit log, environment CRUD

### Phase 8: DevOps
- [x] GitHub Actions, Jenkinsfile, documented image builds, integration tests

### Phase 9: Advanced features
- [x] Kubernetes manifests, second engine, AI mock/scenario generation, analytics

### Checkpoint
- [x] Backend and frontend tests pass
- [x] Compose is healthy
- [x] A started service answers on port 8089
- [x] Browser flows cover login, catalogue, start, mock call, logs, and remaining pages
