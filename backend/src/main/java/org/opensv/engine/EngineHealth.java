package org.opensv.engine;

public record EngineHealth(String engine, String status, String detail) {

	public static EngineHealth up(String engine, String detail) {
		return new EngineHealth(engine, "UP", detail);
	}

	public static EngineHealth down(String engine, String detail) {
		return new EngineHealth(engine, "DOWN", detail);
	}

	public boolean isUp() {
		return "UP".equals(status);
	}
}
