# Scenarios, faults, and templating

Virtual services are useful when they can return success, validation errors, latency, and broken connections on demand. WireMock documents fixed delays, fault types, and response templating. OpenSV exposes those controls on mappings and as reusable scenarios.

Sources: [WireMock simulating faults](https://wiremock.org/docs/simulating-faults/), [WireMock response templating](https://wiremock.org/docs/response-templating/).

## Per-mapping delay

Set **fixed delay** on a mapping to a millisecond value. WireMock receives `fixedDelayMilliseconds`. The in-memory engine sleeps for the same duration before returning the body.

Use a short delay for slow-network tests and a long delay when the client timeout is the behaviour under test.

## Per-mapping faults

Set **fault type** to a WireMock fault name. When a fault is set, WireMock uses `response.fault` instead of a normal body.

| Fault | Behaviour |
|---|---|
| `EMPTY_RESPONSE` | Completely empty response |
| `MALFORMED_RESPONSE_CHUNK` | OK status header, then garbage, then close |
| `RANDOM_DATA_THEN_CLOSE` | Garbage, then close |
| `CONNECTION_RESET_BY_PEER` | Close the connection with `SO_LINGER` 0. Typically surfaces as connection reset on Unix-like systems |

Fault injection is a WireMock execution feature. Prefer **Local WireMock** when the test depends on a reset or malformed response.

## Response templating

Enable templating on a mapping when the response body should use WireMock Handlebars templates. Compose starts WireMock with `--global-response-templating`, and OpenSV adds the `response-template` transformer when the mapping flag is on.

A path-aware balance body can look like:

```handlebars
{"accountId":"{{request.pathSegments.[2]}}","currency":"AUD","availableBalance":"1842.55"}
```

Templating runs on WireMock. The in-memory engine returns the stored body as written.

## Reusable scenarios

**Scenarios** lists seeded profiles. Applying a scenario to a service updates every mapping on that service:

| Scenario | Effect on each mapping |
|---|---|
| Successful response | HTTP 200, no delay, no fault |
| Validation failure | HTTP 400 and `{"error":"validation_failed"}` |
| Authentication failure | HTTP 401 and `{"error":"unauthenticated"}` |
| Forbidden | HTTP 403 and `{"error":"forbidden"}` |
| Not found | HTTP 404 and `{"error":"not_found"}` |
| Server error | HTTP 500 and `{"error":"server_error"}` |
| Service unavailable | HTTP 503 and `{"error":"unavailable"}` |
| High latency | HTTP 200 with a 2000 ms delay |
| Timeout | HTTP 200 with a 15000 ms delay |
| Connection failure | Fault `CONNECTION_RESET_BY_PEER` |
| Stateful payment sequence | HTTP 200 with `{"state":"authorised"}` |

Apply overwrites status, body, delay, and fault on the service mappings. Request matching fields stay as they are. If the service is running, the updated stubs are synced.

The stateful sample currently writes a fixed authorised body. It does not yet advance WireMock scenario state between calls. Use distinct mappings when a flow needs different responses per step.

To restore the original success body after a fault or error scenario, edit the mapping or re-apply **Successful response** and then put the original body back.

## Suggested test sequence

1. Start the service with success mappings.
2. Confirm the client handles the happy path.
3. Apply **High latency** or **Timeout** and confirm client timeouts.
4. Apply **Server error** or **Connection failure** and confirm retries or fallbacks.
5. Restore success mappings before the next suite.

## Related guides

- [Stubbing and matching](stubbing-and-matching.md)
- [Monitoring and testing](monitoring-and-testing.md)
- [Engines](../concepts/engines.md)
