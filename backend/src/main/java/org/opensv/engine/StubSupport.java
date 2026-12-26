package org.opensv.engine;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

public final class StubSupport {

	private static final Pattern PATH_PARAM = Pattern.compile("\\{[^/]+\\}");

	private StubSupport() {
	}

	public static String toUrlPathPattern(String urlPattern) {
		String normalized = urlPattern.startsWith("/") ? urlPattern : "/" + urlPattern;
		return PATH_PARAM.matcher(normalized).replaceAll("[^/]+");
	}

	@SuppressWarnings("unchecked")
	public static Map<String, String> stringMap(Object value) {
		if (!(value instanceof Map<?, ?> map)) {
			return Map.of();
		}
		Map<String, String> result = new LinkedHashMap<>();
		map.forEach((key, item) -> {
			if (key != null && item != null) {
				result.put(String.valueOf(key), String.valueOf(item));
			}
		});
		return result;
	}
}
