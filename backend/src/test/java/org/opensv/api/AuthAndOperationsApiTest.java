package org.opensv.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.opensv.ApiIntegrationTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class AuthAndOperationsApiTest extends ApiIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JsonMapper jsonMapper;

	@Test
	@WithAnonymousUser
	void rejectsAnonymousCatalogueAccess() throws Exception {
		mockMvc.perform(get("/api/v1/projects")).andExpect(status().isUnauthorized());
	}

	@Test
	@WithAnonymousUser
	void logsInWithSeededLocalUser() throws Exception {
		mockMvc.perform(post("/api/v1/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"local@opensv.dev","password":"opensv-local-dev"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("local@opensv.dev"))
				.andExpect(jsonPath("$.roleName").value("ADMIN"));
	}

	@Test
	void listsScenariosSpecificationsAndAnalytics() throws Exception {
		mockMvc.perform(get("/api/v1/scenarios"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].name").isNotEmpty());
		mockMvc.perform(get("/api/v1/specifications"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].name").value("Retail accounts"));
		mockMvc.perform(get("/api/v1/analytics"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.engines").isArray());
		mockMvc.perform(get("/api/v1/audit"))
				.andExpect(status().isOk());
	}

	@Test
	void generatesMappingsFromOpenApi() throws Exception {
		MvcResult specifications = mockMvc.perform(get("/api/v1/specifications")).andExpect(status().isOk()).andReturn();
		JsonNode first = jsonMapper.readTree(specifications.getResponse().getContentAsString()).get(0);
		mockMvc.perform(post("/api/v1/ai/mappings")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"document":%s}
								""".formatted(first.get("document").toString())))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].urlPattern").value("/retail/accounts/{accountId}/balance"));
	}
}
