# OpenSV documentation

OpenSV is an open-source control plane for service virtualisation. Teams create, run, and monitor virtual APIs without depending on downstream systems.

WireMock OSS is the default execution engine. An in-memory engine sits behind the same provider interface.

This documentation set follows the shape used by established open-source mocking projects:

- [WireMock documentation](https://wiremock.org/docs/) organises material by getting started, stubbing, request matching, response templating, fault injection, scenarios, and the admin API.
- [MockServer documentation](https://www.mock-server.com/) organises material as start the server, set up expectations, run test scenarios, and verify requests, with a separate architecture and operations set.

OpenSV keeps that same split. Getting started and guides cover day-to-day use. Concepts explain the control plane and execution plane. Reference pages list configuration, APIs, and data. Operations pages cover local development, Compose, CI, and Kubernetes.

## Start here

| If you want to… | Read |
|---|---|
| Run OpenSV and call the sample mock | [Getting started](getting-started.md) |
| Create your own virtual API | [Create a virtual API](guides/create-a-virtual-api.md) |
| Match requests and shape responses | [Stubbing and matching](guides/stubbing-and-matching.md) |
| Import an OpenAPI document | [OpenAPI and generation](guides/openapi-and-generation.md) |
| Inject latency, HTTP errors, or connection faults | [Scenarios, faults, and templating](guides/scenarios-faults-and-templating.md) |
| Inspect traffic and call a mock from the UI | [Monitoring and testing](guides/monitoring-and-testing.md) |
| Manage users, roles, teams, and environments | [Governance](guides/governance.md) |
| Understand how OpenSV is built | [Architecture](concepts/architecture.md) |
| Look up ports, APIs, or environment variables | [Reference](reference/ports-and-urls.md) |
| Deploy or contribute | [Local development](operations/local-development.md), [Deployment](operations/deployment.md) |

## Documentation map

### Tutorials and guides

- [Getting started](getting-started.md)
- [Create a virtual API](guides/create-a-virtual-api.md)
- [Stubbing and matching](guides/stubbing-and-matching.md)
- [OpenAPI and generation](guides/openapi-and-generation.md)
- [Scenarios, faults, and templating](guides/scenarios-faults-and-templating.md)
- [Monitoring and testing](guides/monitoring-and-testing.md)
- [Governance](guides/governance.md)

### Concepts

- [Architecture](concepts/architecture.md)
- [Engines](concepts/engines.md)
- [Security model](concepts/security.md)

### Reference

- [Ports and URLs](reference/ports-and-urls.md)
- [Configuration](reference/configuration.md)
- [REST API](reference/rest-api.md)
- [Data model](reference/data-model.md)

### Operations

- [Local development](operations/local-development.md)
- [Deployment](operations/deployment.md)
- [Kubernetes](operations/kubernetes.md)
- [CI](operations/ci.md)

### Decisions and history

- [Architecture decision records](decisions/)
- [AI planning and execution records](ai/README.md)

## Runtime at a glance

| Surface | URL |
|---|---|
| UI | http://localhost:3000 |
| Control plane API | http://localhost:8080 |
| Published mock traffic | http://localhost:8089 |
| In-memory engine | http://localhost:8080/runtime/memory |
| API docs | http://localhost:8080/swagger-ui.html |

Local sign-in: `local@opensv.dev` / `opensv-local-dev`.

Point applications and tests at `http://localhost:8089`. WireMock admin stays on the Compose network. The published mock port returns 404 for `/__admin`.

## Project files outside this folder

- [README](../README.md)
- [Contributing](../CONTRIBUTING.md)
- [Security policy](../SECURITY.md)
- [Code of conduct](../CODE_OF_CONDUCT.md)
- [License](../LICENSE)
- [NOTICE](../NOTICE)
