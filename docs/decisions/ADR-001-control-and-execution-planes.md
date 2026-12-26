# ADR-001: Separate control plane from WireMock execution plane

## Status

Accepted

## Date

2026-12-25

## Context

OpenSV must manage virtual services without exposing WireMock administrative APIs to browser users. Future engines should plug in without rewriting the management application.

## Decision

Keep OpenSV as the control plane and WireMock as an independent execution plane. The backend talks to engines through `VirtualisationEngineProvider`. WireMock admin stays on the internal Docker network.

## Alternatives considered

### Embed WireMock in the Spring Boot process

- Pros: simpler local process model
- Cons: couples lifecycle, classloading, and scaling of mocks to the management API
- Rejected: the product requires independent engine instances

### Let the frontend call WireMock admin directly

- Pros: fewer backend endpoints
- Cons: exposes admin APIs, blocks multi-engine support, and leaks execution details
- Rejected: violates the security and architecture requirements

## Consequences

- Phase 1 must prove backend-to-WireMock health checks
- Compose must not publish WireMock admin to the host
- Additional engines implement the same provider interface
