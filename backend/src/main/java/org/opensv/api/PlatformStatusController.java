package org.opensv.api;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.opensv.engine.EngineHealth;
import org.opensv.engine.EngineRegistry;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/platform")
@Tag(name = "Platform", description = "Control plane health and status")
public class PlatformStatusController {

	private final JdbcTemplate jdbcTemplate;
	private final EngineRegistry engineRegistry;

	public PlatformStatusController(DataSource dataSource, EngineRegistry engineRegistry) {
		this.jdbcTemplate = new JdbcTemplate(dataSource);
		this.engineRegistry = engineRegistry;
	}

	@GetMapping("/status")
	@Operation(summary = "Return live status for the backend, database, and virtualisation engine")
	public ResponseEntity<PlatformStatusResponse> status() {
		Map<String, PlatformStatusResponse.ComponentStatus> components = new LinkedHashMap<>();
		components.put("backend", new PlatformStatusResponse.ComponentStatus("UP", "OpenSV API is running"));
		components.put("database", databaseStatus());

		EngineHealth engineHealth = engineRegistry.primary().checkHealth();
		components.put("wiremock", new PlatformStatusResponse.ComponentStatus(engineHealth.status(), engineHealth.detail()));

		boolean up = components.values().stream().allMatch(component -> "UP".equals(component.status()));
		PlatformStatusResponse body = new PlatformStatusResponse(up ? "UP" : "DOWN", Instant.now(), components);
		return ResponseEntity.status(up ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE).body(body);
	}

	private PlatformStatusResponse.ComponentStatus databaseStatus() {
		try {
			Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
			if (result != null && result == 1) {
				return new PlatformStatusResponse.ComponentStatus("UP", "PostgreSQL accepted a query");
			}
			return new PlatformStatusResponse.ComponentStatus("DOWN", "PostgreSQL returned an unexpected result");
		}
		catch (RuntimeException exception) {
			return new PlatformStatusResponse.ComponentStatus("DOWN", "PostgreSQL is unreachable");
		}
	}
}
