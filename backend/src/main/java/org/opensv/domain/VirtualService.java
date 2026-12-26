package org.opensv.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "virtual_service")
public class VirtualService extends AuditedEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "project_id", nullable = false)
	private Project project;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "environment_id", nullable = false)
	private EnvironmentRecord environment;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "engine_instance_id", nullable = false)
	private EngineInstance engineInstance;

	@Column(nullable = false, length = 160)
	private String name;

	@Column(nullable = false, length = 300)
	private String basePath;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 40)
	private ServiceStatus status;

	public Project getProject() {
		return project;
	}

	public void setProject(Project project) {
		this.project = project;
	}

	public EnvironmentRecord getEnvironment() {
		return environment;
	}

	public void setEnvironment(EnvironmentRecord environment) {
		this.environment = environment;
	}

	public EngineInstance getEngineInstance() {
		return engineInstance;
	}

	public void setEngineInstance(EngineInstance engineInstance) {
		this.engineInstance = engineInstance;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getBasePath() {
		return basePath;
	}

	public void setBasePath(String basePath) {
		this.basePath = basePath;
	}

	public ServiceStatus getStatus() {
		return status;
	}

	public void setStatus(ServiceStatus status) {
		this.status = status;
	}
}
