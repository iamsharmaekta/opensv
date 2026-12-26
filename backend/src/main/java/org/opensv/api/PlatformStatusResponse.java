package org.opensv.api;

import java.time.Instant;
import java.util.Map;

public record PlatformStatusResponse(
		String status,
		Instant checkedAt,
		Map<String, ComponentStatus> components) {

	public record ComponentStatus(String status, String detail) {
	}
}
