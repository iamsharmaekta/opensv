package org.opensv.engine;

import java.util.Map;
import java.util.UUID;

public record EngineStub(
		UUID mappingId,
		UUID serviceId,
		String method,
		String urlPattern,
		Map<String, String> queryParameters,
		Map<String, String> requestHeaders,
		String bodyPattern,
		int responseStatus,
		Map<String, String> responseHeaders,
		String responseBody,
		int delayMs,
		int priority,
		String faultType,
		boolean templatingEnabled) {
}
