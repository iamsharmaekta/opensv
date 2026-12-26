# Stubbing and matching

WireMock describes a stub as a request matcher plus a response. OpenSV stores that pair as an API mapping and translates it when a service starts.

Sources: [WireMock stubbing](https://wiremock.org/docs/stubbing/), [WireMock request matching](https://wiremock.org/docs/request-matching/).

## Mapping fields

| Field | Meaning |
|---|---|
| HTTP method | `GET`, `POST`, `PUT`, `PATCH`, `DELETE`, `HEAD`, or `OPTIONS` |
| URL pattern | Path to match. `{name}` segments become a single path element |
| Query parameters | JSON object of exact query matches, for example `{"currency":"AUD"}` |
| Request headers | JSON object of exact header matches |
| Body pattern | JSON body matched with WireMock `equalToJson` |
| Response status | HTTP status from 100 to 599 |
| Response headers | JSON object of response headers |
| Response body | Body returned to the caller |
| Fixed delay | Milliseconds to wait before responding |
| Priority | 1 is highest, 10 is lowest. Default is 5 |
| Fault type | Optional WireMock fault instead of a normal body |
| Templating | When enabled, WireMock response templating is applied |

Query parameters, request headers, and response headers must be valid JSON objects when you set them.

## Path matching

OpenSV converts `{accountId}` style parameters into a path pattern that matches one segment:

```text
/retail/accounts/{accountId}/balance
```

becomes the equivalent of:

```text
/retail/accounts/[^/]+/balance
```

These calls match:

```bash
curl http://localhost:8089/retail/accounts/100245781/balance
curl http://localhost:8089/retail/accounts/999/balance
```

The seeded sample body still returns `accountId` `100245781` unless you enable templating and write a template that copies the path value.

A leading slash is added if the pattern omits it.

## Query, header, and body matching

Exact query match:

```json
{"currency":"AUD"}
```

Exact header match:

```json
{"X-Client":"mobile"}
```

JSON body match:

```json
{"amount":"25.00","currency":"AUD"}
```

On WireMock, query and header values use `equalTo`. Body patterns use `equalToJson`. The in-memory engine currently matches method and path. Use WireMock when you need query, header, body, delay, fault, or templating behaviour.

## Response

A typical JSON mapping:

- Status: `200`
- Response headers: `{"Content-Type":"application/json"}`
- Response body: `{"status":"ok"}`

Priority decides which mapping wins when more than one stub can match. Lower numbers win.

## Lifecycle

| Action | Catalogue | Engine |
|---|---|---|
| Save mapping on a stopped service | Stored | Unchanged |
| Start service | Status `RUNNING` | All service mappings provisioned |
| Save mapping on a running service | Stored | Service stubs resynced |
| Stop service | Status `STOPPED` | Service stubs unloaded |

The browser never talks to WireMock `/__admin`. The backend is the only admin client.

## Related guides

- [Create a virtual API](create-a-virtual-api.md)
- [Scenarios, faults, and templating](scenarios-faults-and-templating.md)
- [Engines](../concepts/engines.md)
