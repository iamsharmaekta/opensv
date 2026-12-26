package org.opensv.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.opensv.ApiIntegrationTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class CatalogueApiTest extends ApiIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JsonMapper jsonMapper;

	@Test
	void managesProjectServiceAndMappingLifecycle() throws Exception {
		MvcResult createdProject = mockMvc.perform(post("/api/v1/projects")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Card authorisation","description":"Issuer authorisation stubs"}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.name").value("Card authorisation"))
				.andReturn();
		String projectId = read(createdProject, "id");

		mockMvc.perform(put("/api/v1/projects/" + projectId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Card authorisation","description":"Updated description"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.description").value("Updated description"));

		MvcResult createdService = mockMvc.perform(post("/api/v1/services")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Issuer auth","basePath":"/cards/auth","projectId":"%s"}
								""".formatted(projectId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("STOPPED"))
				.andExpect(jsonPath("$.environmentCode").value("DEV"))
				.andReturn();
		String serviceId = read(createdService, "id");

		mockMvc.perform(post("/api/v1/services/" + serviceId + "/start"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("RUNNING"));

		MvcResult createdMapping = mockMvc.perform(post("/api/v1/services/" + serviceId + "/mappings")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "httpMethod":"POST",
								  "urlPattern":"/cards/auth",
								  "responseStatus":200,
								  "responseBody":"{\\"approved\\":true}",
								  "fixedDelayMs":0,
								  "priority":5
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.httpMethod").value("POST"))
				.andReturn();
		String mappingId = read(createdMapping, "id");

		mockMvc.perform(get("/api/v1/services/" + serviceId + "/mappings/export"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].urlPattern").value("/cards/auth"));

		mockMvc.perform(post("/api/v1/services/" + serviceId + "/mappings/import")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"mappings":[{
								  "httpMethod":"POST",
								  "urlPattern":"/cards/auth/decline",
								  "responseStatus":402,
								  "fixedDelayMs":0,
								  "priority":4
								}]}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].responseStatus").value(402));

		mockMvc.perform(get("/api/v1/platform/summary"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.projects").isNumber())
				.andExpect(jsonPath("$.apiMappings").isNumber());

		mockMvc.perform(delete("/api/v1/mappings/" + mappingId)).andExpect(status().isNoContent());
		mockMvc.perform(post("/api/v1/services/" + serviceId + "/stop")).andExpect(status().isOk());
		mockMvc.perform(delete("/api/v1/services/" + serviceId)).andExpect(status().isNoContent());
		mockMvc.perform(delete("/api/v1/projects/" + projectId)).andExpect(status().isNoContent());
		mockMvc.perform(get("/api/v1/projects/" + projectId)).andExpect(status().isNotFound());
	}

	@Test
	void listsSeededProjects() throws Exception {
		mockMvc.perform(get("/api/v1/projects"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].name").value("Retail payments"));
	}

	@Test
	void rejectsBlankProjectName() throws Exception {
		mockMvc.perform(post("/api/v1/projects")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":" "}
								"""))
				.andExpect(status().isBadRequest());
	}

	private String read(MvcResult result, String field) throws Exception {
		JsonNode node = jsonMapper.readTree(result.getResponse().getContentAsString());
		return node.get(field).asText();
	}
}
