package org.opensv.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.opensv.engine.wiremock.WireMockEngineProvider;
import org.springframework.web.client.RestClient;

import com.sun.net.httpserver.HttpServer;

class WireMockEngineProviderTest {

	private HttpServer server;
	private String baseUrl;

	@BeforeEach
	void startServer() throws IOException {
		server = HttpServer.create(new InetSocketAddress(0), 0);
		server.start();
		baseUrl = "http://localhost:" + server.getAddress().getPort();
	}

	@AfterEach
	void stopServer() {
		server.stop(0);
	}

	@Test
	void reportsUpWhenHealthEndpointResponds() {
		server.createContext("/__admin/health", exchange -> write(exchange, 200, "healthy"));

		EngineHealth health = provider().checkHealth();

		assertThat(health.isUp()).isTrue();
		assertThat(health.engine()).isEqualTo("wiremock");
	}

	@Test
	void fallsBackToMappingsWhenHealthEndpointIsMissing() {
		server.createContext("/__admin/mappings", exchange -> write(exchange, 200, "{\"mappings\":[]}"));

		EngineHealth health = provider().checkHealth();

		assertThat(health.isUp()).isTrue();
	}

	@Test
	void reportsDownWhenAdminApiIsUnreachable() {
		EngineHealth health = new WireMockEngineProvider(
				RestClient.builder().baseUrl("http://localhost:1").build(),
				tools.jackson.databind.json.JsonMapper.builder().build()).checkHealth();

		assertThat(health.isUp()).isFalse();
		assertThat(health.detail()).doesNotContain("password");
	}

	private WireMockEngineProvider provider() {
		return new WireMockEngineProvider(
				RestClient.builder().baseUrl(baseUrl).build(),
				tools.jackson.databind.json.JsonMapper.builder().build());
	}

	private static void write(com.sun.net.httpserver.HttpExchange exchange, int status, String body) throws IOException {
		byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
		exchange.sendResponseHeaders(status, bytes.length);
		try (OutputStream outputStream = exchange.getResponseBody()) {
			outputStream.write(bytes);
		}
	}
}
