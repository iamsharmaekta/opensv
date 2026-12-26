package org.opensv.catalogue;

import java.util.List;
import java.util.UUID;

import org.opensv.api.BadRequestException;
import org.opensv.api.NotFoundException;
import org.opensv.catalogue.CatalogueDtos.ApiMappingRequest;
import org.opensv.catalogue.CatalogueDtos.ApiMappingResponse;
import org.opensv.catalogue.CatalogueDtos.CatalogueSummary;
import org.opensv.catalogue.CatalogueDtos.EngineInstanceResponse;
import org.opensv.catalogue.CatalogueDtos.EnvironmentResponse;
import org.opensv.catalogue.CatalogueDtos.ProjectRequest;
import org.opensv.catalogue.CatalogueDtos.ProjectResponse;
import org.opensv.catalogue.CatalogueDtos.VirtualServiceRequest;
import org.opensv.catalogue.CatalogueDtos.VirtualServiceResponse;
import org.opensv.domain.ApiMapping;
import org.opensv.domain.EngineInstance;
import org.opensv.domain.EnvironmentRecord;
import org.opensv.domain.Project;
import org.opensv.domain.ServiceStatus;
import org.opensv.domain.UserAccount;
import org.opensv.domain.VirtualService;
import org.opensv.persistence.ApiMappingRepository;
import org.opensv.persistence.EngineInstanceRepository;
import org.opensv.persistence.EnvironmentRepository;
import org.opensv.persistence.ProjectRepository;
import org.opensv.persistence.UserAccountRepository;
import org.opensv.persistence.VirtualServiceRepository;
import org.opensv.runtime.RuntimeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Service
@Transactional
public class CatalogueService {

	private static final String LOCAL_OWNER_EMAIL = "local@opensv.dev";

	private final ProjectRepository projectRepository;
	private final VirtualServiceRepository virtualServiceRepository;
	private final ApiMappingRepository apiMappingRepository;
	private final EnvironmentRepository environmentRepository;
	private final EngineInstanceRepository engineInstanceRepository;
	private final UserAccountRepository userAccountRepository;
	private final AuditService auditService;
	private final JsonMapper jsonMapper;
	private final RuntimeService runtimeService;

	public CatalogueService(
			ProjectRepository projectRepository,
			VirtualServiceRepository virtualServiceRepository,
			ApiMappingRepository apiMappingRepository,
			EnvironmentRepository environmentRepository,
			EngineInstanceRepository engineInstanceRepository,
			UserAccountRepository userAccountRepository,
			AuditService auditService,
			JsonMapper jsonMapper,
			RuntimeService runtimeService) {
		this.projectRepository = projectRepository;
		this.virtualServiceRepository = virtualServiceRepository;
		this.apiMappingRepository = apiMappingRepository;
		this.environmentRepository = environmentRepository;
		this.engineInstanceRepository = engineInstanceRepository;
		this.userAccountRepository = userAccountRepository;
		this.auditService = auditService;
		this.jsonMapper = jsonMapper;
		this.runtimeService = runtimeService;
	}

	@Transactional(readOnly = true)
	public CatalogueSummary summary() {
		return new CatalogueSummary(
				projectRepository.count(),
				virtualServiceRepository.count(),
				virtualServiceRepository.countByStatus(ServiceStatus.RUNNING),
				apiMappingRepository.count());
	}

	@Transactional(readOnly = true)
	public List<ProjectResponse> listProjects(String query) {
		String normalized = blankToNull(query);
		List<Project> projects = normalized == null
				? projectRepository.findAllDetailed()
				: projectRepository.search(normalized);
		return projects.stream().map(this::toProject).toList();
	}

	@Transactional(readOnly = true)
	public ProjectResponse getProject(UUID id) {
		return toProject(requireProject(id));
	}

	public ProjectResponse createProject(ProjectRequest request) {
		Project project = new Project();
		project.setName(request.name().trim());
		project.setDescription(blankToNull(request.description()));
		project.setOwner(localOwner());
		Project saved = projectRepository.save(project);
		auditService.record("CREATE", "PROJECT", saved.getId(), saved.getName());
		return toProject(saved);
	}

	public ProjectResponse updateProject(UUID id, ProjectRequest request) {
		Project project = requireProject(id);
		project.setName(request.name().trim());
		project.setDescription(blankToNull(request.description()));
		auditService.record("UPDATE", "PROJECT", project.getId(), project.getName());
		return toProject(project);
	}

	public void deleteProject(UUID id) {
		Project project = requireProject(id);
		projectRepository.delete(project);
		auditService.record("DELETE", "PROJECT", id, project.getName());
	}

	@Transactional(readOnly = true)
	public List<EnvironmentResponse> listEnvironments() {
		return environmentRepository.findAll().stream()
				.map(environment -> new EnvironmentResponse(environment.getId(), environment.getCode(), environment.getName()))
				.toList();
	}

	@Transactional(readOnly = true)
	public List<EngineInstanceResponse> listEngineInstances() {
		return engineInstanceRepository.findAllWithEngine().stream()
				.map(instance -> new EngineInstanceResponse(
						instance.getId(),
						instance.getName(),
						instance.getEngine().getEngineKey(),
						instance.getBaseUrl(),
						instance.getStatus()))
				.toList();
	}

	@Transactional(readOnly = true)
	public List<VirtualServiceResponse> listServices(UUID projectId) {
		return virtualServiceRepository.search(projectId).stream().map(this::toService).toList();
	}

	@Transactional(readOnly = true)
	public VirtualServiceResponse getService(UUID id) {
		return toService(requireService(id));
	}

	public VirtualServiceResponse createService(VirtualServiceRequest request) {
		if (request.projectId() == null) {
			throw new BadRequestException("projectId is required");
		}
		VirtualService service = new VirtualService();
		applyService(service, request);
		service.setStatus(ServiceStatus.STOPPED);
		VirtualService saved = virtualServiceRepository.save(service);
		auditService.record("CREATE", "VIRTUAL_SERVICE", saved.getId(), saved.getName());
		return toService(requireService(saved.getId()));
	}

	public VirtualServiceResponse updateService(UUID id, VirtualServiceRequest request) {
		VirtualService service = requireService(id);
		applyService(service, request);
		auditService.record("UPDATE", "VIRTUAL_SERVICE", service.getId(), service.getName());
		return toService(service);
	}

	public void deleteService(UUID id) {
		VirtualService service = requireService(id);
		if (service.getStatus() == ServiceStatus.RUNNING) {
			runtimeService.stop(service);
		}
		virtualServiceRepository.delete(service);
		auditService.record("DELETE", "VIRTUAL_SERVICE", id, service.getName());
	}

	public VirtualServiceResponse startService(UUID id) {
		VirtualService service = requireService(id);
		runtimeService.start(service);
		service.setStatus(ServiceStatus.RUNNING);
		auditService.record("START", "VIRTUAL_SERVICE", id, service.getName());
		return toService(service);
	}

	public VirtualServiceResponse stopService(UUID id) {
		VirtualService service = requireService(id);
		runtimeService.stop(service);
		service.setStatus(ServiceStatus.STOPPED);
		auditService.record("STOP", "VIRTUAL_SERVICE", id, service.getName());
		return toService(service);
	}

	@Transactional(readOnly = true)
	public List<ApiMappingResponse> listMappings(UUID serviceId) {
		return apiMappingRepository.search(serviceId).stream().map(this::toMapping).toList();
	}

	@Transactional(readOnly = true)
	public ApiMappingResponse getMapping(UUID id) {
		return toMapping(requireMapping(id));
	}

	public ApiMappingResponse createMapping(UUID serviceId, ApiMappingRequest request) {
		VirtualService service = requireService(serviceId);
		ApiMapping mapping = new ApiMapping();
		mapping.setVirtualService(service);
		applyMapping(mapping, request);
		ApiMapping saved = apiMappingRepository.save(mapping);
		runtimeService.syncIfRunning(service);
		auditService.record("CREATE", "API_MAPPING", saved.getId(), saved.getHttpMethod() + " " + saved.getUrlPattern());
		return toMapping(requireMapping(saved.getId()));
	}

	public ApiMappingResponse updateMapping(UUID id, ApiMappingRequest request) {
		ApiMapping mapping = requireMapping(id);
		applyMapping(mapping, request);
		runtimeService.syncIfRunning(mapping.getVirtualService());
		auditService.record("UPDATE", "API_MAPPING", mapping.getId(), mapping.getHttpMethod() + " " + mapping.getUrlPattern());
		return toMapping(mapping);
	}

	public void deleteMapping(UUID id) {
		ApiMapping mapping = requireMapping(id);
		VirtualService service = mapping.getVirtualService();
		apiMappingRepository.delete(mapping);
		runtimeService.syncIfRunning(service);
		auditService.record("DELETE", "API_MAPPING", id, mapping.getUrlPattern());
	}

	@Transactional(readOnly = true)
	public List<ApiMappingResponse> exportMappings(UUID serviceId) {
		requireService(serviceId);
		return apiMappingRepository.findByVirtualServiceIdOrderByPriorityAscUrlPatternAsc(serviceId).stream()
				.map(this::toMapping)
				.toList();
	}

	public List<ApiMappingResponse> importMappings(UUID serviceId, List<ApiMappingRequest> mappings) {
		return mappings.stream().map(request -> createMapping(serviceId, request)).toList();
	}

	private void applyService(VirtualService service, VirtualServiceRequest request) {
		UUID projectId = request.projectId() != null ? request.projectId() : service.getProject().getId();
		service.setProject(requireProject(projectId));
		service.setName(request.name().trim());
		service.setBasePath(normalizePath(request.basePath()));
		service.setEnvironment(resolveEnvironment(request.environmentId()));
		service.setEngineInstance(resolveEngineInstance(request.engineInstanceId()));
	}

	private void applyMapping(ApiMapping mapping, ApiMappingRequest request) {
		mapping.setHttpMethod(request.httpMethod());
		mapping.setUrlPattern(normalizePath(request.urlPattern()));
		mapping.setQueryParameters(validateJson(request.queryParameters(), "queryParameters"));
		mapping.setRequestHeaders(validateJson(request.requestHeaders(), "requestHeaders"));
		mapping.setBodyPattern(blankToNull(request.bodyPattern()));
		mapping.setResponseStatus(request.responseStatus());
		mapping.setResponseHeaders(validateJson(request.responseHeaders(), "responseHeaders"));
		mapping.setResponseBody(blankToNull(request.responseBody()));
		mapping.setFixedDelayMs(request.fixedDelayMs());
		mapping.setPriority(request.priority());
		mapping.setFaultType(blankToNull(request.faultType()));
		mapping.setTemplatingEnabled(Boolean.TRUE.equals(request.templatingEnabled()));
	}

	private EnvironmentRecord resolveEnvironment(UUID environmentId) {
		if (environmentId != null) {
			return environmentRepository.findById(environmentId)
					.orElseThrow(() -> new NotFoundException("Environment not found"));
		}
		return environmentRepository.findByCode("DEV")
				.orElseThrow(() -> new NotFoundException("Default DEV environment is missing"));
	}

	private EngineInstance resolveEngineInstance(UUID engineInstanceId) {
		if (engineInstanceId != null) {
			return engineInstanceRepository.findById(engineInstanceId)
					.orElseThrow(() -> new NotFoundException("Engine instance not found"));
		}
		return engineInstanceRepository.findAllWithEngine().stream()
				.findFirst()
				.orElseThrow(() -> new NotFoundException("No virtualisation engine instance is configured"));
	}

	private Project requireProject(UUID id) {
		return projectRepository.findById(id).orElseThrow(() -> new NotFoundException("Project not found"));
	}

	private VirtualService requireService(UUID id) {
		return virtualServiceRepository.findDetailedById(id)
				.orElseThrow(() -> new NotFoundException("Virtual service not found"));
	}

	private ApiMapping requireMapping(UUID id) {
		return apiMappingRepository.findDetailedById(id)
				.orElseThrow(() -> new NotFoundException("API mapping not found"));
	}

	private UserAccount localOwner() {
		return userAccountRepository.findByEmail(LOCAL_OWNER_EMAIL)
				.orElseThrow(() -> new NotFoundException("Local owner account is missing"));
	}

	private ProjectResponse toProject(Project project) {
		return new ProjectResponse(
				project.getId(),
				project.getName(),
				project.getDescription(),
				project.getOwner().getDisplayName(),
				project.getTeam() == null ? null : project.getTeam().getName(),
				project.getCreatedAt(),
				project.getUpdatedAt());
	}

	private VirtualServiceResponse toService(VirtualService service) {
		return new VirtualServiceResponse(
				service.getId(),
				service.getProject().getId(),
				service.getProject().getName(),
				service.getEnvironment().getId(),
				service.getEnvironment().getCode(),
				service.getEngineInstance().getId(),
				service.getEngineInstance().getName(),
				service.getName(),
				service.getBasePath(),
				service.getStatus(),
				service.getCreatedAt(),
				service.getUpdatedAt());
	}

	private ApiMappingResponse toMapping(ApiMapping mapping) {
		return new ApiMappingResponse(
				mapping.getId(),
				mapping.getVirtualService().getId(),
				mapping.getVirtualService().getName(),
				mapping.getVirtualService().getProject().getId(),
				mapping.getHttpMethod(),
				mapping.getUrlPattern(),
				mapping.getQueryParameters(),
				mapping.getRequestHeaders(),
				mapping.getBodyPattern(),
				mapping.getResponseStatus(),
				mapping.getResponseHeaders(),
				mapping.getResponseBody(),
				mapping.getFixedDelayMs(),
				mapping.getPriority(),
				mapping.getFaultType(),
				mapping.isTemplatingEnabled(),
				mapping.getCreatedAt(),
				mapping.getUpdatedAt());
	}

	private String validateJson(String value, String field) {
		String normalized = blankToNull(value);
		if (normalized == null) {
			return null;
		}
		try {
			jsonMapper.readTree(normalized);
			return normalized;
		}
		catch (JacksonException exception) {
			throw new BadRequestException(field + " must be valid JSON");
		}
	}

	private static String normalizePath(String path) {
		String trimmed = path.trim();
		return trimmed.startsWith("/") ? trimmed : "/" + trimmed;
	}

	private static String blankToNull(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}
}
