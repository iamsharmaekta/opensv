package org.opensv.ops;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.opensv.api.BadRequestException;
import org.opensv.catalogue.CatalogueDtos.ApiMappingRequest;
import org.opensv.domain.HttpMethodName;
import org.springframework.stereotype.Component;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Component
public class OpenApiMappingGenerator {

	private final JsonMapper jsonMapper;

	public OpenApiMappingGenerator(JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	public List<ApiMappingRequest> generate(String document) {
		JsonNode root;
		try {
			root = jsonMapper.readTree(document);
		}
		catch (RuntimeException exception) {
			throw new BadRequestException("OpenAPI document must be valid JSON");
		}
		JsonNode paths = root.path("paths");
		if (!paths.isObject()) {
			throw new BadRequestException("OpenAPI document must contain a paths object");
		}
		List<ApiMappingRequest> mappings = new ArrayList<>();
		Iterator<String> pathNames = paths.propertyNames().iterator();
		while (pathNames.hasNext()) {
			String path = pathNames.next();
			JsonNode operations = paths.get(path);
			Iterator<String> methods = operations.propertyNames().iterator();
			while (methods.hasNext()) {
				String method = methods.next();
				HttpMethodName httpMethod = parseMethod(method);
				if (httpMethod == null) {
					continue;
				}
				JsonNode operation = operations.get(method);
				JsonNode response = firstSuccess(operation.path("responses"));
				mappings.add(new ApiMappingRequest(
						httpMethod,
						path,
						null,
						null,
						null,
						responseStatus(operation.path("responses")),
						"{\"Content-Type\":\"application/json\"}",
						exampleBody(response),
						0,
						5,
						null,
						false));
			}
		}
		if (mappings.isEmpty()) {
			throw new BadRequestException("OpenAPI document did not contain any HTTP operations");
		}
		return mappings;
	}

	private static HttpMethodName parseMethod(String method) {
		try {
			return HttpMethodName.valueOf(method.toUpperCase());
		}
		catch (IllegalArgumentException exception) {
			return null;
		}
	}

	private static JsonNode firstSuccess(JsonNode responses) {
		if (responses.has("200")) {
			return responses.get("200");
		}
		if (responses.has("201")) {
			return responses.get("201");
		}
		Iterator<JsonNode> values = responses.iterator();
		return values.hasNext() ? values.next() : null;
	}

	private static int responseStatus(JsonNode responses) {
		if (responses.has("200")) {
			return 200;
		}
		if (responses.has("201")) {
			return 201;
		}
		Iterator<String> names = responses.propertyNames().iterator();
		if (names.hasNext()) {
			try {
				return Integer.parseInt(names.next());
			}
			catch (NumberFormatException ignored) {
				return 200;
			}
		}
		return 200;
	}

	private String exampleBody(JsonNode response) {
		if (response == null) {
			return "{}";
		}
		JsonNode example = response.path("content").path("application/json").path("example");
		if (!example.isMissingNode() && !example.isNull()) {
			return example.toString();
		}
		return "{\"generated\":true}";
	}
}
