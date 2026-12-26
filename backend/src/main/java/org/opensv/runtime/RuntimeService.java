package org.opensv.runtime;

import java.util.List;
import java.util.UUID;

import org.opensv.api.EngineUnavailableException;
import org.opensv.domain.ApiMapping;
import org.opensv.domain.EngineInstance;
import org.opensv.domain.VirtualService;
import org.opensv.engine.EngineRegistry;
import org.opensv.engine.EngineStub;
import org.opensv.engine.StubFactory;
import org.opensv.engine.VirtualisationEngineProvider;
import org.opensv.persistence.ApiMappingRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

@Service
public class RuntimeService {

	private final ApiMappingRepository apiMappingRepository;
	private final EngineRegistry engineRegistry;
	private final StubFactory stubFactory;

	public RuntimeService(
			ApiMappingRepository apiMappingRepository,
			EngineRegistry engineRegistry,
			StubFactory stubFactory) {
		this.apiMappingRepository = apiMappingRepository;
		this.engineRegistry = engineRegistry;
		this.stubFactory = stubFactory;
	}

	public void start(VirtualService service) {
		EngineInstance instance = service.getEngineInstance();
		try {
			provider(instance).provision(instance.getBaseUrl(), service.getId(), stubsFor(service.getId()));
		}
		catch (RestClientException exception) {
			throw new EngineUnavailableException("The virtualisation engine could not provision stubs");
		}
	}

	public void stop(VirtualService service) {
		EngineInstance instance = service.getEngineInstance();
		try {
			provider(instance).unload(instance.getBaseUrl(), service.getId());
		}
		catch (RestClientException exception) {
			throw new EngineUnavailableException("The virtualisation engine could not unload stubs");
		}
	}

	public void syncIfRunning(VirtualService service) {
		if (service.getStatus() == org.opensv.domain.ServiceStatus.RUNNING) {
			start(service);
		}
	}

	private List<EngineStub> stubsFor(UUID serviceId) {
		return apiMappingRepository.findByVirtualServiceIdOrderByPriorityAscUrlPatternAsc(serviceId).stream()
				.map(this::withService)
				.map(stubFactory::from)
				.toList();
	}

	private ApiMapping withService(ApiMapping mapping) {
		mapping.getVirtualService().getId();
		return mapping;
	}

	private VirtualisationEngineProvider provider(EngineInstance instance) {
		return engineRegistry.require(instance.getEngine().getEngineKey());
	}
}
