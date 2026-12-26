# ADR-003: Provision engines on start and authenticate with server sessions

## Status

Accepted

## Date

2026-12-25

## Context

Phase 2 stored catalogue state without deploying stubs. Later phases need live WireMock behaviour, a second engine to prove the provider seam, request journals, and authenticated access to the control plane.

## Decision

Start and stop call `VirtualisationEngineProvider` to provision or unload stubs on the assigned engine instance. The browser never calls WireMock admin. Request journals are imported into `request_log`. Authentication uses server sessions and BCrypt. Roles are VIEWER, DEVELOPER, and ADMIN. An in-memory engine serves `/runtime/memory` so the provider interface is not WireMock-only.

## Consequences

- A RUNNING service answers on the published mock port
- Catalogue APIs require a session except login and platform status
- Local Compose seeds `local@opensv.dev` for development only
