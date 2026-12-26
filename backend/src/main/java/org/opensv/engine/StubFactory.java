package org.opensv.engine;

import java.util.Map;

import org.opensv.domain.ApiMapping;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

@Component
public class StubFactory {

	private final JsonMapper jsonMapper;

	public StubFactory(JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	public EngineStub from(ApiMapping mapping) {
		return new EngineStub(
				mapping.getId(),
				mapping.getVirtualService().getId(),
				mapping.getHttpMethod().name(),
				mapping.getUrlPattern(),
				parseMap(mapping.getQueryParameters()),
				parseMap(mapping.getRequestHeaders()),
				mapping.getBodyPattern(),
				mapping.getResponseStatus(),
				parseMap(mapping.getResponseHeaders()),
				mapping.getResponseBody(),
				mapping.getFixedDelayMs(),
				mapping.getPriority(),
				mapping.getFaultType(),
				mapping.isTemplatingEnabled());
	}

	private Map<String, String> parseMap(String json) {
		if (json == null || json.isBlank()) {
			return Map.of();
		}
		return StubSupport.stringMap(jsonMapper.readValue(json, Map.class));
	}
}
