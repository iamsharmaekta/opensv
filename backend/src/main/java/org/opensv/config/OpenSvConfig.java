package org.opensv.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableConfigurationProperties(OpenSvProperties.class)
public class OpenSvConfig {

	@Bean(name = "wireMockRestClient")
	RestClient wireMockRestClient(RestClient.Builder builder, OpenSvProperties properties) {
		JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory();
		requestFactory.setReadTimeout(properties.wiremock().readTimeout());
		return builder
				.baseUrl(properties.wiremock().baseUrl())
				.requestFactory(requestFactory)
				.build();
	}

	@Bean
	WebMvcConfigurer corsConfigurer(OpenSvProperties properties) {
		return new WebMvcConfigurer() {
			@Override
			public void addCorsMappings(CorsRegistry registry) {
				registry.addMapping("/api/**")
						.allowedOrigins(properties.cors().allowedOrigins().toArray(String[]::new))
						.allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
						.allowedHeaders("*")
						.allowCredentials(true);
			}
		};
	}
}
