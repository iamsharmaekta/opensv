package org.opensv.catalogue;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.opensv.domain.HttpMethodName;
import org.opensv.domain.ServiceStatus;

public final class CatalogueDtos {

	private CatalogueDtos() {
	}

	public record ProjectRequest(
			@NotBlank @Size(max = 160) String name,
			@Size(max = 2000) String description) {
	}

	public record ProjectResponse(
			UUID id,
			String name,
			String description,
			String ownerName,
			String teamName,
			Instant createdAt,
			Instant updatedAt) {
	}

	public record EnvironmentResponse(UUID id, String code, String name) {
	}

	public record EngineInstanceResponse(UUID id, String name, String engineKey, String baseUrl, String status) {
	}

	public record VirtualServiceRequest(
			@NotBlank @Size(max = 160) String name,
			@NotBlank @Size(max = 300) String basePath,
			UUID projectId,
			UUID environmentId,
			UUID engineInstanceId) {
	}

	public record VirtualServiceResponse(
			UUID id,
			UUID projectId,
			String projectName,
			UUID environmentId,
			String environmentCode,
			UUID engineInstanceId,
			String engineInstanceName,
			String name,
			String basePath,
			ServiceStatus status,
			Instant createdAt,
			Instant updatedAt) {
	}

	public record ApiMappingRequest(
			@NotNull HttpMethodName httpMethod,
			@NotBlank @Size(max = 500) String urlPattern,
			String queryParameters,
			String requestHeaders,
			String bodyPattern,
			@Min(100) @Max(599) int responseStatus,
			String responseHeaders,
			String responseBody,
			@Min(0) int fixedDelayMs,
			@Min(1) @Max(10) int priority,
			String faultType,
			Boolean templatingEnabled) {
	}

	public record ApiMappingResponse(
			UUID id,
			UUID virtualServiceId,
			String virtualServiceName,
			UUID projectId,
			HttpMethodName httpMethod,
			String urlPattern,
			String queryParameters,
			String requestHeaders,
			String bodyPattern,
			int responseStatus,
			String responseHeaders,
			String responseBody,
			int fixedDelayMs,
			int priority,
			String faultType,
			boolean templatingEnabled,
			Instant createdAt,
			Instant updatedAt) {
	}

	public record MappingImportRequest(@NotNull List<@Valid ApiMappingRequest> mappings) {
	}

	public record CatalogueSummary(
			long projects,
			long virtualServices,
			long activeVirtualServices,
			long apiMappings) {
	}
}
