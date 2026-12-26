package org.opensv.engine;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.opensv.api.NotFoundException;
import org.springframework.stereotype.Component;

@Component
public class EngineRegistry {

	private final Map<String, VirtualisationEngineProvider> providers;

	public EngineRegistry(List<VirtualisationEngineProvider> providers) {
		this.providers = providers.stream()
				.collect(Collectors.toMap(VirtualisationEngineProvider::engineId, Function.identity()));
	}

	public VirtualisationEngineProvider primary() {
		return require("wiremock");
	}

	public VirtualisationEngineProvider require(String engineKey) {
		VirtualisationEngineProvider provider = providers.get(engineKey);
		if (provider == null) {
			throw new NotFoundException("No engine provider is registered for " + engineKey);
		}
		return provider;
	}

	public List<String> engineIds() {
		return providers.keySet().stream().sorted().toList();
	}
}
