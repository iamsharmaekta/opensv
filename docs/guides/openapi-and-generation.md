# OpenAPI and generation

MockServer and WireMock both support building mocks from an API contract. OpenSV stores OpenAPI JSON on a project, then generates mappings from `paths`.

Source: [MockServer OpenAPI](https://www.mock-server.com/mock_server/getting_started.html) use-case index, OpenSV `OpenApiMappingGenerator`.

## Store a specification

1. Open **API Specifications**.
2. Choose a project.
3. Enter a name and version label.
4. Paste an OpenAPI 3 JSON document.
5. Save.

The seed data already includes **Retail accounts** `1.0.0` on the Retail payments project.

The document must be JSON. YAML OpenAPI files need to be converted before import. The generator looks for a `paths` object and skips keys that are not HTTP methods.

## Generate mappings into a service

1. Create or choose a virtual service in the same project.
2. On **API Specifications**, generate mappings from the stored document into that service.

For each path and method, OpenSV creates a mapping with:

- The OpenAPI path as the URL pattern, including `{param}` segments
- The first 2xx response status, or `200` if none is present
- `Content-Type: application/json`
- An example body taken from the response content when one exists
- Priority `5`
- Templating off
- No fault

Generation appends mappings. It does not delete existing ones. Review the result on **API Mappings**, then start or resync the service.

## Draft mappings without saving a specification

**Settings → OpenAPI-assisted mapping generation** posts a document to `/api/v1/ai/mappings` and shows the generated mapping JSON. That draft is not written to a service until you create the mappings yourself or use specification generate.

The generator works offline from the OpenAPI document. Optional `OPENSV_AI_BASE_URL` and `OPENSV_AI_API_KEY` settings exist for an OpenAI-compatible endpoint. The current mapping generator still builds drafts from the OpenAPI paths and examples.

`POST /api/v1/ai/scenarios` returns the existing scenario catalogue.

## Example document

```json
{
  "openapi": "3.0.3",
  "info": { "title": "Payments", "version": "1.0.0" },
  "paths": {
    "/payments/status": {
      "get": {
        "summary": "Payment status",
        "responses": {
          "200": {
            "description": "OK",
            "content": {
              "application/json": {
                "example": { "status": "ok" }
              }
            }
          }
        }
      }
    }
  }
}
```

After generate and start, `GET http://localhost:8089/payments/status` returns the example body.

## Related guides

- [Stubbing and matching](stubbing-and-matching.md)
- [Create a virtual API](create-a-virtual-api.md)
