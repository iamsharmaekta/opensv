package org.opensv.api;

import java.util.List;
import java.util.UUID;

import org.opensv.catalogue.CatalogueDtos.ApiMappingRequest;
import org.opensv.catalogue.CatalogueDtos.ApiMappingResponse;
import org.opensv.catalogue.CatalogueDtos.CatalogueSummary;
import org.opensv.catalogue.CatalogueDtos.EngineInstanceResponse;
import org.opensv.catalogue.CatalogueDtos.EnvironmentResponse;
import org.opensv.catalogue.CatalogueDtos.MappingImportRequest;
import org.opensv.catalogue.CatalogueDtos.ProjectRequest;
import org.opensv.catalogue.CatalogueDtos.ProjectResponse;
import org.opensv.catalogue.CatalogueDtos.VirtualServiceRequest;
import org.opensv.catalogue.CatalogueDtos.VirtualServiceResponse;
import org.opensv.catalogue.CatalogueService;
import org.springframework.http.HttpStatus;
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

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Catalogue", description = "Projects, virtual services, and API mappings")
public class CatalogueController {

	private final CatalogueService catalogueService;

	public CatalogueController(CatalogueService catalogueService) {
		this.catalogueService = catalogueService;
	}

	@GetMapping("/platform/summary")
	public CatalogueSummary summary() {
		return catalogueService.summary();
	}

	@GetMapping("/projects")
	public List<ProjectResponse> listProjects(@RequestParam(required = false) String q) {
		return catalogueService.listProjects(q);
	}

	@PostMapping("/projects")
	@ResponseStatus(HttpStatus.CREATED)
	public ProjectResponse createProject(@Valid @RequestBody ProjectRequest request) {
		return catalogueService.createProject(request);
	}

	@GetMapping("/projects/{id}")
	public ProjectResponse getProject(@PathVariable UUID id) {
		return catalogueService.getProject(id);
	}

	@PutMapping("/projects/{id}")
	public ProjectResponse updateProject(@PathVariable UUID id, @Valid @RequestBody ProjectRequest request) {
		return catalogueService.updateProject(id, request);
	}

	@DeleteMapping("/projects/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteProject(@PathVariable UUID id) {
		catalogueService.deleteProject(id);
	}

	@GetMapping("/environments")
	public List<EnvironmentResponse> listEnvironments() {
		return catalogueService.listEnvironments();
	}

	@GetMapping("/engine-instances")
	public List<EngineInstanceResponse> listEngineInstances() {
		return catalogueService.listEngineInstances();
	}

	@GetMapping("/services")
	public List<VirtualServiceResponse> listServices(@RequestParam(required = false) UUID projectId) {
		return catalogueService.listServices(projectId);
	}

	@PostMapping("/services")
	@ResponseStatus(HttpStatus.CREATED)
	public VirtualServiceResponse createService(@Valid @RequestBody VirtualServiceRequest request) {
		return catalogueService.createService(request);
	}

	@GetMapping("/services/{id}")
	public VirtualServiceResponse getService(@PathVariable UUID id) {
		return catalogueService.getService(id);
	}

	@PutMapping("/services/{id}")
	public VirtualServiceResponse updateService(@PathVariable UUID id, @Valid @RequestBody VirtualServiceRequest request) {
		return catalogueService.updateService(id, request);
	}

	@DeleteMapping("/services/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteService(@PathVariable UUID id) {
		catalogueService.deleteService(id);
	}

	@PostMapping("/services/{id}/start")
	public VirtualServiceResponse startService(@PathVariable UUID id) {
		return catalogueService.startService(id);
	}

	@PostMapping("/services/{id}/stop")
	public VirtualServiceResponse stopService(@PathVariable UUID id) {
		return catalogueService.stopService(id);
	}

	@GetMapping("/mappings")
	public List<ApiMappingResponse> listMappings(@RequestParam(required = false) UUID serviceId) {
		return catalogueService.listMappings(serviceId);
	}

	@PostMapping("/services/{serviceId}/mappings")
	@ResponseStatus(HttpStatus.CREATED)
	public ApiMappingResponse createMapping(@PathVariable UUID serviceId, @Valid @RequestBody ApiMappingRequest request) {
		return catalogueService.createMapping(serviceId, request);
	}

	@GetMapping("/mappings/{id}")
	public ApiMappingResponse getMapping(@PathVariable UUID id) {
		return catalogueService.getMapping(id);
	}

	@PutMapping("/mappings/{id}")
	public ApiMappingResponse updateMapping(@PathVariable UUID id, @Valid @RequestBody ApiMappingRequest request) {
		return catalogueService.updateMapping(id, request);
	}

	@DeleteMapping("/mappings/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteMapping(@PathVariable UUID id) {
		catalogueService.deleteMapping(id);
	}

	@GetMapping("/services/{serviceId}/mappings/export")
	public List<ApiMappingResponse> exportMappings(@PathVariable UUID serviceId) {
		return catalogueService.exportMappings(serviceId);
	}

	@PostMapping("/services/{serviceId}/mappings/import")
	public List<ApiMappingResponse> importMappings(
			@PathVariable UUID serviceId,
			@Valid @RequestBody MappingImportRequest request) {
		return catalogueService.importMappings(serviceId, request.mappings());
	}
}
