package org.opensv;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@WithMockUser(username = "local@opensv.dev", roles = "ADMIN")
public abstract class ApiIntegrationTest {

	public static final GenericContainer<?> WIREMOCK = new GenericContainer<>(DockerImageName.parse("wiremock/wiremock:3.13.3"))
			.withExposedPorts(8080)
			.waitingFor(Wait.forHttp("/__admin/mappings").forStatusCode(200));

	static {
		WIREMOCK.start();
	}

	@DynamicPropertySource
	static void registerWireMock(DynamicPropertyRegistry registry) {
		registry.add(
				"opensv.wiremock.base-url",
				() -> "http://" + WIREMOCK.getHost() + ":" + WIREMOCK.getMappedPort(8080));
		registry.add("opensv.mock.public-base-url", () -> "http://localhost:8089");
	}
}
