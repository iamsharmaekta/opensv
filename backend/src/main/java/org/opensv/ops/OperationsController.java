package org.opensv.ops;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.opensv.api.BadRequestException;
import org.opensv.api.NotFoundException;
import org.opensv.catalogue.AuditService;
import org.opensv.catalogue.CatalogueDtos.ApiMappingRequest;
import org.opensv.catalogue.CatalogueService;
import org.opensv.config.OpenSvProperties;
import org.opensv.domain.ApiSpecification;
import org.opensv.domain.EnvironmentRecord;
import org.opensv.domain.Project;
import org.opensv.domain.RequestLog;
import org.opensv.domain.Scenario;
import org.opensv.domain.Team;
import org.opensv.domain.UserAccount;
import org.opensv.engine.EngineRegistry;
import org.opensv.persistence.ApiSpecificationRepository;
import org.opensv.persistence.AuditEventRepository;
import org.opensv.persistence.EnvironmentRepository;
import org.opensv.persistence.ProjectRepository;
import org.opensv.persistence.RequestLogRepository;
import org.opensv.persistence.ScenarioRepository;
import org.opensv.persistence.TeamRepository;
import org.opensv.persistence.UserAccountRepository;
import org.opensv.runtime.JournalSyncService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/v1")
public class OperationsController {

	private final ScenarioRepository scenarioRepository;
	private final ApiSpecificationRepository specificationRepository;
	private final RequestLogRepository requestLogRepository;
	private final EnvironmentRepository environmentRepository;
	private final TeamRepository teamRepository;
	private final UserAccountRepository userAccountRepository;
	private final ProjectRepository projectRepository;
	private final AuditEventRepository auditEventRepository;
	private final CatalogueService catalogueService;
	private final OpenApiMappingGenerator mappingGenerator;
	private final AuditService auditService;
	private final PasswordEncoder passwordEncoder;
	private final JournalSyncService journalSyncService;
	private final EngineRegistry engineRegistry;
	private final OpenSvProperties properties;
	private final JdbcTemplate jdbcTemplate;

	public OperationsController(
			ScenarioRepository scenarioRepository,
			ApiSpecificationRepository specificationRepository,
			RequestLogRepository requestLogRepository,
			EnvironmentRepository environmentRepository,
			TeamRepository teamRepository,
			UserAccountRepository userAccountRepository,
			ProjectRepository projectRepository,
			AuditEventRepository auditEventRepository,
			CatalogueService catalogueService,
			OpenApiMappingGenerator mappingGenerator,
			AuditService auditService,
			PasswordEncoder passwordEncoder,
			JournalSyncService journalSyncService,
			EngineRegistry engineRegistry,
			OpenSvProperties properties,
			JdbcTemplate jdbcTemplate) {
		this.scenarioRepository = scenarioRepository;
		this.specificationRepository = specificationRepository;
		this.requestLogRepository = requestLogRepository;
		this.environmentRepository = environmentRepository;
		this.teamRepository = teamRepository;
		this.userAccountRepository = userAccountRepository;
		this.projectRepository = projectRepository;
		this.auditEventRepository = auditEventRepository;
		this.catalogueService = catalogueService;
		this.mappingGenerator = mappingGenerator;
		this.auditService = auditService;
		this.passwordEncoder = passwordEncoder;
		this.journalSyncService = journalSyncService;
		this.engineRegistry = engineRegistry;
		this.properties = properties;
		this.jdbcTemplate = jdbcTemplate;
	}

	@GetMapping("/scenarios")
	public List<ScenarioResponse> scenarios() {
		return scenarioRepository.findAll().stream().map(this::toScenario).toList();
	}

	@PostMapping("/scenarios/{id}/apply")
	public List<?> applyScenario(@PathVariable UUID id, @RequestBody ApplyScenarioRequest request) {
		Scenario scenario = scenarioRepository.findById(id).orElseThrow(() -> new NotFoundException("Scenario not found"));
		if (request.serviceId() == null) {
			throw new BadRequestException("serviceId is required");
		}
		catalogueService.listMappings(request.serviceId()).forEach(mapping -> catalogueService.updateMapping(
				mapping.id(),
				new ApiMappingRequest(
						mapping.httpMethod(),
						mapping.urlPattern(),
						mapping.queryParameters(),
						mapping.requestHeaders(),
						mapping.bodyPattern(),
						scenario.getHttpStatus() == null ? mapping.responseStatus() : scenario.getHttpStatus(),
						mapping.responseHeaders(),
						scenario.getResponseBody() == null ? mapping.responseBody() : scenario.getResponseBody(),
						scenario.getDelayMs(),
						mapping.priority(),
						scenario.getFaultType(),
						mapping.templatingEnabled())));
		auditService.record("APPLY", "SCENARIO", id, scenario.getName());
		return catalogueService.listMappings(request.serviceId());
	}

	@GetMapping("/specifications")
	public List<SpecificationResponse> specifications() {
		return specificationRepository.findAllDetailed().stream().map(this::toSpecification).toList();
	}

	@PostMapping("/specifications")
	@ResponseStatus(HttpStatus.CREATED)
	public SpecificationResponse createSpecification(@Valid @RequestBody SpecificationRequest request) {
		Project project = projectRepository.findById(request.projectId())
				.orElseThrow(() -> new NotFoundException("Project not found"));
		ApiSpecification specification = new ApiSpecification();
		specification.setProject(project);
		specification.setName(request.name().trim());
		specification.setVersionLabel(request.versionLabel().trim());
		specification.setDocument(request.document());
		ApiSpecification saved = specificationRepository.save(specification);
		auditService.record("CREATE", "API_SPECIFICATION", saved.getId(), saved.getName());
		return toSpecification(saved);
	}

	@PostMapping("/specifications/{id}/generate")
	public List<?> generateMappings(@PathVariable UUID id, @RequestBody GenerateRequest request) {
		ApiSpecification specification = specificationRepository.findById(id)
				.orElseThrow(() -> new NotFoundException("Specification not found"));
		if (request.serviceId() == null) {
			throw new BadRequestException("serviceId is required");
		}
		mappingGenerator.generate(specification.getDocument())
				.forEach(mapping -> catalogueService.createMapping(request.serviceId(), mapping));
		auditService.record("GENERATE", "API_SPECIFICATION", id, specification.getName());
		return catalogueService.listMappings(request.serviceId());
	}

	@GetMapping("/requests")
	@Transactional(readOnly = true)
	public List<RequestLogResponse> requests(
			@RequestParam(required = false) UUID serviceId,
			@RequestParam(required = false) String q) {
		journalSyncService.sync();
		String query = q == null || q.isBlank() ? null : q.trim();
		List<RequestLog> logs;
		if (serviceId != null && query != null) {
			logs = requestLogRepository.searchByServiceAndQuery(serviceId, query);
		}
		else if (serviceId != null) {
			logs = requestLogRepository.findByServiceId(serviceId);
		}
		else if (query != null) {
			logs = requestLogRepository.searchByQuery(query);
		}
		else {
			logs = requestLogRepository.findAllDetailed();
		}
		return logs.stream().map(this::toRequest).toList();
	}

	@GetMapping("/analytics")
	public AnalyticsResponse analytics() {
		journalSyncService.sync();
		List<RequestLog> logs = requestLogRepository.findAll();
		long errors = logs.stream().filter(log -> log.getResponseStatus() != null && log.getResponseStatus() >= 400).count();
		double average = logs.stream()
				.filter(log -> log.getDurationMs() != null)
				.mapToInt(RequestLog::getDurationMs)
				.average()
				.orElse(0);
		Map<String, Long> byStatus = new LinkedHashMap<>();
		logs.forEach(log -> {
			String key = log.getResponseStatus() == null ? "unknown" : String.valueOf(log.getResponseStatus());
			byStatus.merge(key, 1L, Long::sum);
		});
		return new AnalyticsResponse(logs.size(), errors, Math.round(average), byStatus, engineRegistry.engineIds());
	}

	@PostMapping("/tester")
	public TesterResponse test(@RequestBody TesterRequest request) {
		if (request.url() == null || request.url().isBlank()) {
			throw new BadRequestException("url is required");
		}
		assertAllowedTesterUrl(request.url());
		String targetUrl = resolveTesterUrl(request.url());
		long started = System.currentTimeMillis();
		try {
			return RestClient.create()
					.method(org.springframework.http.HttpMethod.valueOf(request.method() == null ? "GET" : request.method()))
					.uri(targetUrl)
					.contentType(MediaType.APPLICATION_JSON)
					.body(request.body() == null ? "" : request.body())
					.exchange((clientRequest, clientResponse) -> new TesterResponse(
							clientResponse.getStatusCode().value(),
							clientResponse.bodyTo(String.class),
							System.currentTimeMillis() - started));
		}
		catch (RuntimeException exception) {
			return new TesterResponse(0, exception.getMessage(), System.currentTimeMillis() - started);
		}
	}

	@PostMapping("/ai/mappings")
	public List<ApiMappingRequest> generateAiMappings(@RequestBody AiRequest request) {
		if (request.document() == null || request.document().isBlank()) {
			throw new BadRequestException("document is required");
		}
		return mappingGenerator.generate(request.document());
	}

	@GetMapping("/projects/{id}/permissions")
	public List<PermissionResponse> permissions(@PathVariable UUID id) {
		return jdbcTemplate.query(
				"""
						select p.user_id, u.email, p.role_name
						from project_permission p
						join app_user u on u.id = p.user_id
						where p.project_id = ?
						order by u.email
						""",
				(rs, rowNum) -> new PermissionResponse(
						rs.getObject("user_id", UUID.class),
						rs.getString("email"),
						rs.getString("role_name")),
				id);
	}

	@PostMapping("/projects/{id}/permissions")
	@ResponseStatus(HttpStatus.CREATED)
	public PermissionResponse grantPermission(@PathVariable UUID id, @RequestBody PermissionRequest request) {
		UserAccount user = userAccountRepository.findByEmail(request.email().trim().toLowerCase())
				.orElseThrow(() -> new NotFoundException("User not found"));
		jdbcTemplate.update(
				"""
						insert into project_permission (project_id, user_id, role_name)
						values (?, ?, ?)
						on conflict (project_id, user_id) do update set role_name = excluded.role_name
						""",
				id,
				user.getId(),
				request.roleName().trim().toUpperCase());
		auditService.record("GRANT", "PROJECT_PERMISSION", id, user.getEmail());
		return new PermissionResponse(user.getId(), user.getEmail(), request.roleName().trim().toUpperCase());
	}

	@PostMapping("/ai/scenarios")
	public List<ScenarioResponse> generateAiScenarios() {
		return scenarios();
	}

	@PostMapping("/environments")
	@ResponseStatus(HttpStatus.CREATED)
	public EnvironmentAdminResponse createEnvironment(@Valid @RequestBody EnvironmentRequest request) {
		EnvironmentRecord environment = new EnvironmentRecord();
		environment.setCode(request.code().trim().toUpperCase());
		environment.setName(request.name().trim());
		EnvironmentRecord saved = environmentRepository.save(environment);
		auditService.record("CREATE", "ENVIRONMENT", saved.getId(), saved.getCode());
		return new EnvironmentAdminResponse(saved.getId(), saved.getCode(), saved.getName());
	}

	@PutMapping("/environments/{id}")
	public EnvironmentAdminResponse updateEnvironment(@PathVariable UUID id, @Valid @RequestBody EnvironmentRequest request) {
		EnvironmentRecord environment = environmentRepository.findById(id)
				.orElseThrow(() -> new NotFoundException("Environment not found"));
		environment.setCode(request.code().trim().toUpperCase());
		environment.setName(request.name().trim());
		auditService.record("UPDATE", "ENVIRONMENT", id, environment.getCode());
		return new EnvironmentAdminResponse(environment.getId(), environment.getCode(), environment.getName());
	}

	@DeleteMapping("/environments/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteEnvironment(@PathVariable UUID id) {
		environmentRepository.deleteById(id);
		auditService.record("DELETE", "ENVIRONMENT", id, id.toString());
	}

	@GetMapping("/teams")
	public List<TeamResponse> teams() {
		return teamRepository.findAll().stream().map(team -> new TeamResponse(team.getId(), team.getName())).toList();
	}

	@PostMapping("/teams")
	@ResponseStatus(HttpStatus.CREATED)
	public TeamResponse createTeam(@Valid @RequestBody TeamRequest request) {
		Team team = new Team();
		team.setName(request.name().trim());
		Team saved = teamRepository.save(team);
		auditService.record("CREATE", "TEAM", saved.getId(), saved.getName());
		return new TeamResponse(saved.getId(), saved.getName());
	}

	@GetMapping("/users")
	public List<UserResponse> users() {
		return userAccountRepository.findAll().stream()
				.map(user -> new UserResponse(user.getId(), user.getEmail(), user.getDisplayName(), user.getRoleName()))
				.toList();
	}

	@PostMapping("/users")
	@ResponseStatus(HttpStatus.CREATED)
	public UserResponse createUser(@Valid @RequestBody UserRequest request) {
		UserAccount user = new UserAccount();
		user.setEmail(request.email().trim().toLowerCase());
		user.setDisplayName(request.displayName().trim());
		user.setPasswordHash(passwordEncoder.encode(request.password()));
		user.setRoleName(request.roleName() == null ? "VIEWER" : request.roleName().trim().toUpperCase());
		UserAccount saved = userAccountRepository.save(user);
		auditService.record("CREATE", "USER", saved.getId(), saved.getEmail());
		return new UserResponse(saved.getId(), saved.getEmail(), saved.getDisplayName(), saved.getRoleName());
	}

	@GetMapping("/audit")
	public List<AuditResponse> audit() {
		return auditEventRepository.findTop100ByOrderByOccurredAtDesc().stream()
				.map(event -> new AuditResponse(
						event.getId(),
						event.getActorEmail(),
						event.getAction(),
						event.getResourceType(),
						event.getResourceId(),
						event.getDetail(),
						event.getOccurredAt()))
				.toList();
	}

	private void assertAllowedTesterUrl(String url) {
		String allowed = properties.mock() == null || properties.mock().publicBaseUrl() == null
				? "http://localhost:8089"
				: properties.mock().publicBaseUrl();
		if (url.startsWith(allowed)
				|| url.startsWith("http://localhost:8089")
				|| url.startsWith("http://127.0.0.1:8089")
				|| url.startsWith("http://localhost:8080/runtime/memory")
				|| url.startsWith("http://127.0.0.1:8080/runtime/memory")) {
			return;
		}
		throw new BadRequestException("Tester URLs must target the published mock port or the in-memory engine");
	}

	private String resolveTesterUrl(String url) {
		String wiremock = properties.wiremock().baseUrl();
		if (url.startsWith("http://localhost:8089")) {
			return wiremock + url.substring("http://localhost:8089".length());
		}
		if (url.startsWith("http://127.0.0.1:8089")) {
			return wiremock + url.substring("http://127.0.0.1:8089".length());
		}
		String publicBase = properties.mock() == null ? null : properties.mock().publicBaseUrl();
		if (publicBase != null && url.startsWith(publicBase)) {
			return wiremock + url.substring(publicBase.length());
		}
		return url;
	}

	private ScenarioResponse toScenario(Scenario scenario) {
		return new ScenarioResponse(
				scenario.getId(),
				scenario.getName(),
				scenario.getKind(),
				scenario.getDescription(),
				scenario.getHttpStatus(),
				scenario.getDelayMs(),
				scenario.getFaultType());
	}

	private SpecificationResponse toSpecification(ApiSpecification specification) {
		return new SpecificationResponse(
				specification.getId(),
				specification.getProject().getId(),
				specification.getProject().getName(),
				specification.getName(),
				specification.getVersionLabel(),
				specification.getDocument());
	}

	private RequestLogResponse toRequest(RequestLog log) {
		return new RequestLogResponse(
				log.getId(),
				log.getVirtualService() == null ? null : log.getVirtualService().getId(),
				log.getVirtualService() == null ? null : log.getVirtualService().getName(),
				log.getHttpMethod(),
				log.getRequestUrl(),
				log.getRequestHeaders(),
				log.getRequestBody(),
				log.getResponseStatus(),
				log.getResponseBody(),
				log.getDurationMs(),
				log.getOccurredAt());
	}

	public record ScenarioResponse(UUID id, String name, String kind, String description, Integer httpStatus, int delayMs, String faultType) {
	}

	public record ApplyScenarioRequest(UUID serviceId) {
	}

	public record SpecificationRequest(UUID projectId, @NotBlank String name, @NotBlank String versionLabel, @NotBlank String document) {
	}

	public record SpecificationResponse(UUID id, UUID projectId, String projectName, String name, String versionLabel, String document) {
	}

	public record GenerateRequest(UUID serviceId) {
	}

	public record RequestLogResponse(
			UUID id,
			UUID virtualServiceId,
			String virtualServiceName,
			String httpMethod,
			String requestUrl,
			String requestHeaders,
			String requestBody,
			Integer responseStatus,
			String responseBody,
			Integer durationMs,
			Instant occurredAt) {
	}

	public record AnalyticsResponse(long requestVolume, long errorCount, long averageDurationMs, Map<String, Long> statusDistribution, List<String> engines) {
	}

	public record TesterRequest(String method, String url, String body) {
	}

	public record TesterResponse(int status, String body, long durationMs) {
	}

	public record AiRequest(String document, String prompt) {
	}

	public record EnvironmentRequest(@NotBlank String code, @NotBlank String name) {
	}

	public record EnvironmentAdminResponse(UUID id, String code, String name) {
	}

	public record TeamRequest(@NotBlank String name) {
	}

	public record TeamResponse(UUID id, String name) {
	}

	public record UserRequest(@NotBlank String email, @NotBlank String displayName, @NotBlank String password, String roleName) {
	}

	public record UserResponse(UUID id, String email, String displayName, String roleName) {
	}

	public record AuditResponse(UUID id, String actorEmail, String action, String resourceType, UUID resourceId, String detail, Instant occurredAt) {
	}

	public record PermissionRequest(@NotBlank String email, @NotBlank String roleName) {
	}

	public record PermissionResponse(UUID userId, String email, String roleName) {
	}
}
