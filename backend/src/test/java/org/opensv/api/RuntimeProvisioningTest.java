package org.opensv.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.opensv.ApiIntegrationTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

class RuntimeProvisioningTest extends ApiIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void startPublishesSeededBalanceStub() throws Exception {
		mockMvc.perform(post("/api/v1/services/70000000-0000-0000-0000-000000000001/start"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("RUNNING"));

		HttpResponse<String> response = HttpClient.newHttpClient().send(
				HttpRequest.newBuilder()
						.uri(URI.create("http://" + WIREMOCK.getHost() + ":" + WIREMOCK.getMappedPort(8080)
								+ "/retail/accounts/100245781/balance"))
						.GET()
						.build(),
				HttpResponse.BodyHandlers.ofString());

		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.body()).contains("1842.55");

		mockMvc.perform(post("/api/v1/services/70000000-0000-0000-0000-000000000001/stop"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("STOPPED"));
	}
}
