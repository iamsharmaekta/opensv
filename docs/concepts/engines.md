# Engines

OpenSV talks to execution engines through `VirtualisationEngineProvider`. The catalogue stores which engine instance a virtual service uses. Start, stop, and mapping sync go through that provider.

WireMock is the production-shaped engine. The in-memory engine exists so the same control plane can drive a second runtime.

## Provider contract

Each provider supplies:

- An engine key such as `wiremock` or `memory`
- A health check
- Provision of all stubs for one virtual service
- Unload of those stubs
- Journal entries for later import

`EngineRegistry` looks up the provider from the instance engine key. Platform status and analytics report registered engine identifiers.

## WireMock OSS

Seeded instance: **Local WireMock**

- Engine key: `wiremock`
- Compose URL: `http://wiremock:8080`
- Public mock URL: `http://localhost:8089`
- Image: `wiremock/wiremock:3.13.3`
- Startup flags: `--global-response-templating --disable-banner`

On provision, OpenSV translates each mapping into a WireMock stub:

- `urlPathPattern` from the OpenSV URL pattern
- Query and header `equalTo` matchers
- `equalToJson` body matcher
- Status, headers, body, delay, fault, and optional `response-template`
- Metadata `opensvServiceId` and `opensvMappingId`

Unload lists `/__admin/mappings` and deletes stubs whose metadata service id matches.

`EngineInstanceUrlSynchronizer` overwrites the stored WireMock instance URL from `opensv.wiremock.base-url` so Compose and local processes can use different admin addresses.

WireMock admin is reachable only on the Compose network. Host traffic uses the nginx proxy on 8089.

## In-memory engine

Seeded instance: **Local in-memory**

- Engine key: `memory`
- Instance URL: `memory://local`
- Public traffic: `http://localhost:8080/runtime/memory`

Stubs live in the backend process. Matching uses HTTP method and the converted path pattern. The controller can apply a fixed delay and return the stored status and body.

Use this engine to prove a second provider, or for simple path-based stubs. Use WireMock when you need query, header, body matching, faults, templating, or the published mock port.

A missing match returns HTTP 404 with `{"error":"no_stub"}`.

## Choosing an engine

| Need | Engine |
|---|---|
| Call mocks from apps and tests on port 8089 | Local WireMock |
| Query, header, or JSON body matching | Local WireMock |
| Faults or Handlebars templating | Local WireMock |
| Prove the provider seam or a simple path stub | Local in-memory |

Create the virtual service against the chosen instance. The mapping editor is the same for both.

## Health

Platform status checks the primary engine and reports whether the execution plane is reachable. Compose healthchecks wait for WireMock `/__admin/mappings` on the internal network and for the proxy `/health` endpoint on 8089.

## Related pages

- [Architecture](architecture.md)
- [Stubbing and matching](../guides/stubbing-and-matching.md)
- [Configuration](../reference/configuration.md)
