package org.opensv.runtime;

import org.opensv.config.OpenSvProperties;
import org.opensv.persistence.EngineInstanceRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class EngineInstanceUrlSynchronizer implements ApplicationRunner {

	private final EngineInstanceRepository engineInstanceRepository;
	private final OpenSvProperties properties;

	public EngineInstanceUrlSynchronizer(
			EngineInstanceRepository engineInstanceRepository,
			OpenSvProperties properties) {
		this.engineInstanceRepository = engineInstanceRepository;
		this.properties = properties;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		engineInstanceRepository.findAllWithEngine().stream()
				.filter(instance -> "wiremock".equals(instance.getEngine().getEngineKey()))
				.findFirst()
				.ifPresent(instance -> instance.setBaseUrl(properties.wiremock().baseUrl()));
	}
}
