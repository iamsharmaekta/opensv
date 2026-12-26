package org.opensv.engine.wiremock;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.opensv.engine.EngineHealth;
import org.opensv.engine.EngineJournalEntry;
import org.opensv.engine.EngineStub;
import org.opensv.engine.StubSupport;
import org.opensv.engine.VirtualisationEngineProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Component
public class WireMockEngineProvider implements VirtualisationEngineProvider {

	private static final Logger log = LoggerFactory.getLogger(WireMockEngineProvider.class);

	private final RestClient defaultClient;
	private final JsonMapper jsonMapper;

	public WireMockEngineProvider(
			@Qualifier("wireMockRestClient") RestClient wireMockRestClient,
			JsonMapper jsonMapper) {
		this.defaultClient = wireMockRestClient;
		this.jsonMapper = jsonMapper;
	}

	@Override
	public String engineId() {
		return "wiremock";
	}

	@Override
	public EngineHealth checkHealth() {
		return checkHealth(defaultClient);
	}

	@Override
	public EngineHealth checkHealth(String adminBaseUrl) {
		return checkHealth(client(adminBaseUrl));
	}

	@Override
	public void provision(String adminBaseUrl, UUID serviceId, List<EngineStub> stubs) {
		RestClient client = client(adminBaseUrl);
		unload(client, serviceId);
		for (EngineStub stub : stubs) {
			client.post()
					.uri("/__admin/mappings")
					.contentType(MediaType.APPLICATION_JSON)
					.body(toWireMockStub(stub))
					.retrieve()
					.toBodilessEntity();
		}
	}

	@Override
	public void unload(String adminBaseUrl, UUID serviceId) {
		unload(client(adminBaseUrl), serviceId);
	}

	@Override
	public List<EngineJournalEntry> readJournal(String adminBaseUrl) {
		try {
			String body = client(adminBaseUrl).get()
					.uri("/__admin/requests")
					.accept(MediaType.APPLICATION_JSON)
					.retrieve()
					.body(String.class);
			JsonNode root = jsonMapper.readTree(body == null ? "{}" : body);
			List<EngineJournalEntry> entries = new ArrayList<>();
			for (JsonNode request : root.path("requests")) {
				JsonNode req = request.path("request");
				JsonNode res = request.path("response");
				entries.add(new EngineJournalEntry(
						text(request, "id"),
						text(req, "method"),
						text(req, "url"),
						req.path("headers").toString(),
						text(req, "body"),
						res.path("status").isNumber() ? res.path("status").asInt() : null,
						text(res, "body"),
						request.path("timing").path("totalTime").isNumber()
								? request.path("timing").path("totalTime").asInt()
								: null,
						Instant.now()));
			}
			return entries;
		}
		catch (RuntimeException exception) {
			log.warn("WireMock journal read failed");
			return List.of();
		}
	}

	private EngineHealth checkHealth(RestClient client) {
		try {
			client.get().uri("/__admin/health").accept(MediaType.ALL).retrieve().toBodilessEntity();
			return EngineHealth.up(engineId(), "WireMock admin health endpoint responded");
		}
		catch (RestClientException healthException) {
			log.debug("WireMock /__admin/health check failed, falling back to mappings", healthException);
			try {
				client.get().uri("/__admin/mappings").accept(MediaType.APPLICATION_JSON).retrieve().toBodilessEntity();
				return EngineHealth.up(engineId(), "WireMock admin mappings endpoint responded");
			}
			catch (RestClientException mappingsException) {
				log.warn("WireMock health check failed");
				return EngineHealth.down(engineId(), "WireMock admin API is unreachable");
			}
		}
	}

	private void unload(RestClient client, UUID serviceId) {
		String body = client.get()
				.uri("/__admin/mappings")
				.accept(MediaType.APPLICATION_JSON)
				.retrieve()
				.body(String.class);
		JsonNode mappings = jsonMapper.readTree(body == null ? "{}" : body).path("mappings");
		for (JsonNode mapping : mappings) {
			String mappedService = mapping.path("metadata").path("opensvServiceId").asText();
			if (serviceId.toString().equals(mappedService)) {
				client.delete()
						.uri("/__admin/mappings/" + mapping.path("id").asText())
						.retrieve()
						.toBodilessEntity();
			}
		}
	}

	private Map<String, Object> toWireMockStub(EngineStub stub) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("method", stub.method());
		request.put("urlPathPattern", StubSupport.toUrlPathPattern(stub.urlPattern()));
		if (!stub.queryParameters().isEmpty()) {
			Map<String, Object> query = new LinkedHashMap<>();
			stub.queryParameters().forEach((key, value) -> query.put(key, Map.of("equalTo", value)));
			request.put("queryParameters", query);
		}
		if (!stub.requestHeaders().isEmpty()) {
			Map<String, Object> headers = new LinkedHashMap<>();
			stub.requestHeaders().forEach((key, value) -> headers.put(key, Map.of("equalTo", value)));
			request.put("headers", headers);
		}
		if (stub.bodyPattern() != null && !stub.bodyPattern().isBlank()) {
			request.put("bodyPatterns", List.of(Map.of("equalToJson", stub.bodyPattern())));
		}

		Map<String, Object> response = new LinkedHashMap<>();
		response.put("status", stub.responseStatus());
		if (!stub.responseHeaders().isEmpty()) {
			response.put("headers", stub.responseHeaders());
		}
		if (stub.responseBody() != null) {
			response.put("body", stub.responseBody());
		}
		if (stub.delayMs() > 0) {
			response.put("fixedDelayMilliseconds", stub.delayMs());
		}
		if (stub.faultType() != null && !stub.faultType().isBlank()) {
			response.put("fault", stub.faultType());
		}
		if (stub.templatingEnabled()) {
			response.put("transformers", List.of("response-template"));
		}

		Map<String, Object> mapping = new LinkedHashMap<>();
		mapping.put("id", stub.mappingId().toString());
		mapping.put("priority", stub.priority());
		mapping.put("request", request);
		mapping.put("response", response);
		mapping.put("metadata", Map.of(
				"opensvServiceId", stub.serviceId().toString(),
				"opensvMappingId", stub.mappingId().toString()));
		return mapping;
	}

	private RestClient client(String adminBaseUrl) {
		if (adminBaseUrl == null || adminBaseUrl.isBlank()) {
			return defaultClient;
		}
		return RestClient.builder().baseUrl(adminBaseUrl).build();
	}

	private static String text(JsonNode node, String field) {
		JsonNode value = node.path(field);
		return value.isMissingNode() || value.isNull() ? null : value.asText();
	}
}
