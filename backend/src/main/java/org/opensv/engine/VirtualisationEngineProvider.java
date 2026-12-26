package org.opensv.engine;

import java.util.List;
import java.util.UUID;

/**
 * Control-plane seam for virtualisation engines. Implementations provision stubs,
 * unload them, and read the request journal without exposing admin APIs to the UI.
 */
public interface VirtualisationEngineProvider {

	String engineId();

	EngineHealth checkHealth();

	EngineHealth checkHealth(String adminBaseUrl);

	void provision(String adminBaseUrl, UUID serviceId, List<EngineStub> stubs);

	void unload(String adminBaseUrl, UUID serviceId);

	List<EngineJournalEntry> readJournal(String adminBaseUrl);
}
