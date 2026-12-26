package org.opensv.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "virtualisation_engine")
public class VirtualisationEngine extends AuditedEntity {

	@Column(nullable = false, unique = true, length = 40)
	private String engineKey;

	@Column(nullable = false, length = 80)
	private String displayName;

	public String getEngineKey() {
		return engineKey;
	}

	public void setEngineKey(String engineKey) {
		this.engineKey = engineKey;
	}

	public String getDisplayName() {
		return displayName;
	}

	public void setDisplayName(String displayName) {
		this.displayName = displayName;
	}
}
