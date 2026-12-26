package org.opensv.runtime;

import java.util.List;
import java.util.UUID;

import org.opensv.domain.EngineInstance;
import org.opensv.domain.RequestLog;
import org.opensv.domain.VirtualService;
import org.opensv.engine.EngineJournalEntry;
import org.opensv.engine.EngineRegistry;
import org.opensv.persistence.EngineInstanceRepository;
import org.opensv.persistence.RequestLogRepository;
import org.opensv.persistence.VirtualServiceRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JournalSyncService {

	private final EngineInstanceRepository engineInstanceRepository;
	private final RequestLogRepository requestLogRepository;
	private final VirtualServiceRepository virtualServiceRepository;
	private final EngineRegistry engineRegistry;

	public JournalSyncService(
			EngineInstanceRepository engineInstanceRepository,
			RequestLogRepository requestLogRepository,
			VirtualServiceRepository virtualServiceRepository,
			EngineRegistry engineRegistry) {
		this.engineInstanceRepository = engineInstanceRepository;
		this.requestLogRepository = requestLogRepository;
		this.virtualServiceRepository = virtualServiceRepository;
		this.engineRegistry = engineRegistry;
	}

	@Scheduled(fixedDelay = 4000)
	@Transactional
	public void sync() {
		List<VirtualService> services = virtualServiceRepository.search(null);
		for (EngineInstance instance : engineInstanceRepository.findAllWithEngine()) {
			var provider = engineRegistry.require(instance.getEngine().getEngineKey());
			if (provider == null) {
				continue;
			}
			List<EngineJournalEntry> entries = provider.readJournal(instance.getBaseUrl());
			for (EngineJournalEntry entry : entries) {
				if (entry.engineRequestId() == null
						|| requestLogRepository.findByEngineRequestId(entry.engineRequestId()).isPresent()) {
					continue;
				}
				RequestLog log = new RequestLog();
				log.setId(UUID.randomUUID());
				log.setEngineRequestId(entry.engineRequestId());
				log.setHttpMethod(entry.method() == null ? "GET" : entry.method());
				log.setRequestUrl(entry.url() == null ? "/" : entry.url());
				log.setRequestHeaders(entry.requestHeaders());
				log.setRequestBody(entry.requestBody());
				log.setResponseStatus(entry.responseStatus());
				log.setResponseBody(entry.responseBody());
				log.setDurationMs(entry.durationMs());
				log.setOccurredAt(entry.occurredAt());
				log.setVirtualService(matchService(services, entry.url()));
				requestLogRepository.save(log);
			}
		}
	}

	private VirtualService matchService(List<VirtualService> services, String url) {
		if (url == null) {
			return null;
		}
		return services.stream()
				.filter(service -> url.startsWith(service.getBasePath()))
				.findFirst()
				.orElse(null);
	}
}
