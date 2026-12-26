package org.opensv.engine.memory;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class MemoryMockController {

	private final InMemoryEngineProvider engineProvider;

	public MemoryMockController(InMemoryEngineProvider engineProvider) {
		this.engineProvider = engineProvider;
	}

	@RequestMapping("/runtime/memory/**")
	public ResponseEntity<String> serve(HttpServletRequest request) {
		String path = request.getRequestURI().substring("/runtime/memory".length());
		if (path.isBlank()) {
			path = "/";
		}
		InMemoryEngineProvider.MatchResult match = engineProvider.match(request.getMethod(), path);
		if (match == null) {
			return ResponseEntity.status(404).body("{\"error\":\"no_stub\"}");
		}
		if (match.stub().delayMs() > 0) {
			try {
				Thread.sleep(match.stub().delayMs());
			}
			catch (InterruptedException exception) {
				Thread.currentThread().interrupt();
			}
		}
		return ResponseEntity.status(match.stub().responseStatus())
				.body(match.stub().responseBody() == null ? "" : match.stub().responseBody());
	}
}
