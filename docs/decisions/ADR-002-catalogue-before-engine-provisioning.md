# ADR-002: Persist catalogue state before provisioning WireMock stubs

## Status

Accepted

## Date

2026-12-25

## Context

Phase 2 introduces projects, virtual services, and API mappings. The execution plane still needs a dedicated provisioning path: translating OpenSV mappings into WireMock stubs, handling start and stop against a live engine, and keeping admin APIs off the browser.

## Decision

Phase 2 stores catalogue data in PostgreSQL and exposes REST APIs plus UI screens. Start and stop update the virtual service status in the control plane only. Mapping create, edit, import, and export also stay in the control plane. WireMock stub deployment is Phase 3, behind `VirtualisationEngineProvider`.

## Alternatives considered

### Provision WireMock stubs in the same phase as the catalogue

- Pros: a started service would immediately answer mock traffic
- Cons: mixes persistence, matching semantics, and engine lifecycle before the data model is stable
- Rejected: Phase 3 owns engine provisioning so matching and admin isolation can be tested on their own

### Keep Phase 2 as APIs only, with Coming Soon screens

- Pros: smaller UI surface
- Cons: contributors cannot exercise the APIs without curl or Swagger
- Rejected: the existing Projects, Services, and Mappings routes should use the live catalogue

## Consequences

- A service marked RUNNING is not yet serving stubs on port 8089
- The UI must say that start and stop are control-plane status until Phase 3
- Flyway V2 and V3 own the schema and the banking sample data
