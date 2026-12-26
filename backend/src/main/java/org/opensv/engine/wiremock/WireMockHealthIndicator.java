package org.opensv.engine.wiremock;

import org.opensv.engine.EngineHealth;
import org.opensv.engine.EngineRegistry;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class WireMockHealthIndicator implements HealthIndicator {

	private final EngineRegistry engineRegistry;

	public WireMockHealthIndicator(EngineRegistry engineRegistry) {
		this.engineRegistry = engineRegistry;
	}

	@Override
	public Health health() {
		EngineHealth engineHealth = engineRegistry.primary().checkHealth();
		Health.Builder builder = engineHealth.isUp() ? Health.up() : Health.down();
		return builder
				.withDetail("engine", engineHealth.engine())
				.withDetail("detail", engineHealth.detail())
				.build();
	}
}
