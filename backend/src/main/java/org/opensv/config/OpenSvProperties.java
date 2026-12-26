package org.opensv.config;

import java.time.Duration;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "opensv")
public record OpenSvProperties(Cors cors, Wiremock wiremock, Mock mock, Ai ai) {

	public record Cors(List<String> allowedOrigins) {
	}

	public record Wiremock(String baseUrl, Duration connectTimeout, Duration readTimeout) {
	}

	public record Mock(String publicBaseUrl) {
	}

	public record Ai(String baseUrl, String apiKey, String model) {
	}
}
