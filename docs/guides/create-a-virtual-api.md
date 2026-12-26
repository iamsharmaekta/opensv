# Create a virtual API

A virtual API in OpenSV is a project, a virtual service, and one or more mappings. The service is the unit you start and stop. Mappings are the stubs that answer traffic.

This follows the MockServer loop of setup, call, and verify, with OpenSV storing the catalogue in PostgreSQL.

## Concepts

| Object | Role |
|---|---|
| Project | Groups related virtual services, specifications, and permissions |
| Environment | Labels a service as DEV, SIT, UAT, PRE-PRODUCTION, or a custom stage |
| Engine instance | Where stubs are deployed. Seeded instances are **Local WireMock** and **Local in-memory** |
| Virtual service | Named API with a base path, environment, engine, and `STOPPED` or `RUNNING` status |
| Mapping | One request match and one response, delay, or fault |

## Create the catalogue

Sign in at http://localhost:3000 as `local@opensv.dev`.

### Project

1. Open **Projects**.
2. Create a project. Name is required. Description is optional.
3. The signed-in user becomes the owner.

### Virtual service

1. Open **Virtual Services**.
2. Create a service:
   - Project: the project you just created
   - Name: for example `Payments`
   - Base path: for example `/payments`
   - Environment: defaults to the first available environment if omitted
   - Engine: **Local WireMock** for traffic on port 8089, or **Local in-memory** for traffic on `/runtime/memory`
3. Leave the service stopped until at least one mapping exists, or start it and add mappings afterwards.

### Mapping

1. Open **API Mappings**, or open the service details page and add a mapping there.
2. Set method, URL pattern, response status, headers, and body.
3. Save.

If the parent service is `RUNNING`, OpenSV syncs the mapping to the engine immediately.

## Start, call, stop

Start deploys every mapping on that service to the assigned engine.

```bash
curl http://localhost:8089/payments/status
```

For the in-memory engine, call the backend runtime path instead:

```bash
curl http://localhost:8080/runtime/memory/payments/status
```

Stop removes those stubs from the engine. Catalogue rows stay in PostgreSQL, so you can start the service again later.

## Import and export mappings

On **API Mappings** you can export the selected service mappings as JSON and import a list of mapping objects back into that service. Import creates catalogue rows. If the service is running, the new stubs are provisioned with the rest of the service.

## Edit and delete

- Editing a mapping on a running service updates the live stub.
- Deleting a mapping on a running service unloads that stub.
- Deleting a service or project removes the related catalogue rows. Stop a running service before you rely on the mock URL going away in a shared environment.

## Sample data

Compose seeds:

- User `local@opensv.dev` with role `ADMIN`
- Team **Retail payments**
- Environments DEV, SIT, UAT, PRE-PRODUCTION
- Project **Retail payments**
- Service **Account balance**, initially `STOPPED`
- Mapping `GET /retail/accounts/{accountId}/balance`

Use that sample to confirm the stack, then create project-specific services for your own APIs.

## Related guides

- [Stubbing and matching](stubbing-and-matching.md)
- [OpenAPI and generation](openapi-and-generation.md)
- [Monitoring and testing](monitoring-and-testing.md)
