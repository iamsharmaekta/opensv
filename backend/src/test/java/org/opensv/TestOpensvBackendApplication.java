package org.opensv;

import org.springframework.boot.SpringApplication;

public class TestOpensvBackendApplication {

	public static void main(String[] args) {
		SpringApplication.from(OpensvBackendApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
