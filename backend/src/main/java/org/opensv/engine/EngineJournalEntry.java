package org.opensv.engine;

import java.time.Instant;

public record EngineJournalEntry(
		String engineRequestId,
		String method,
		String url,
		String requestHeaders,
		String requestBody,
		Integer responseStatus,
		String responseBody,
		Integer durationMs,
		Instant occurredAt) {
}
