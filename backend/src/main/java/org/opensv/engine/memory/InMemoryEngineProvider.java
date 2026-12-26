package org.opensv.engine.memory;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.opensv.engine.EngineHealth;
import org.opensv.engine.EngineJournalEntry;
import org.opensv.engine.EngineStub;
import org.opensv.engine.StubSupport;
import org.opensv.engine.VirtualisationEngineProvider;
import org.springframework.stereotype.Component;

@Component
public class InMemoryEngineProvider implements VirtualisationEngineProvider {

	private final Map<UUID, List<EngineStub>> stubsByService = new ConcurrentHashMap<>();
	private final List<EngineJournalEntry> journal = new CopyOnWriteArrayList<>();

	@Override
	public String engineId() {
		return "memory";
	}

	@Override
	public EngineHealth checkHealth() {
		return EngineHealth.up(engineId(), "In-memory engine is available");
	}

	@Override
	public EngineHealth checkHealth(String adminBaseUrl) {
		return checkHealth();
	}

	@Override
	public void provision(String adminBaseUrl, UUID serviceId, List<EngineStub> stubs) {
		stubsByService.put(serviceId, List.copyOf(stubs));
	}

	@Override
	public void unload(String adminBaseUrl, UUID serviceId) {
		stubsByService.remove(serviceId);
	}

	@Override
	public List<EngineJournalEntry> readJournal(String adminBaseUrl) {
		return List.copyOf(journal);
	}

	public MatchResult match(String method, String path) {
		for (List<EngineStub> stubs : stubsByService.values()) {
			for (EngineStub stub : stubs) {
				if (stub.method().equalsIgnoreCase(method)
						&& path.matches(StubSupport.toUrlPathPattern(stub.urlPattern()))) {
					EngineJournalEntry entry = new EngineJournalEntry(
							UUID.randomUUID().toString(),
							method,
							path,
							null,
							null,
							stub.responseStatus(),
							stub.responseBody(),
							stub.delayMs(),
							Instant.now());
					journal.add(entry);
					return new MatchResult(stub, entry);
				}
			}
		}
		return null;
	}

	public record MatchResult(EngineStub stub, EngineJournalEntry journalEntry) {
	}

	public List<EngineStub> activeStubs() {
		List<EngineStub> stubs = new ArrayList<>();
		stubsByService.values().forEach(stubs::addAll);
		return stubs;
	}
}
