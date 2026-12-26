package org.opensv.api;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.opensv.ApiIntegrationTest;
import org.opensv.engine.EngineHealth;
import org.opensv.engine.EngineRegistry;
import org.opensv.engine.VirtualisationEngineProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

class PlatformStatusControllerTest extends ApiIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private EngineRegistry engineRegistry;

	@Test
	void returnsUpWhenDatabaseAndEngineAreHealthy() throws Exception {
		VirtualisationEngineProvider engineProvider = mock(VirtualisationEngineProvider.class);
		when(engineRegistry.primary()).thenReturn(engineProvider);
		when(engineProvider.checkHealth()).thenReturn(EngineHealth.up("wiremock", "ok"));

		mockMvc.perform(get("/api/v1/platform/status"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"))
				.andExpect(jsonPath("$.components.database.status").value("UP"))
				.andExpect(jsonPath("$.components.wiremock.status").value("UP"));
	}

	@Test
	void returnsServiceUnavailableWhenEngineIsDown() throws Exception {
		VirtualisationEngineProvider engineProvider = mock(VirtualisationEngineProvider.class);
		when(engineRegistry.primary()).thenReturn(engineProvider);
		when(engineProvider.checkHealth()).thenReturn(EngineHealth.down("wiremock", "WireMock admin API is unreachable"));

		mockMvc.perform(get("/api/v1/platform/status"))
				.andExpect(status().isServiceUnavailable())
				.andExpect(jsonPath("$.status").value("DOWN"))
				.andExpect(jsonPath("$.components.wiremock.status").value("DOWN"));
	}
}
