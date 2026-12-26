package org.opensv.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "environment")
public class EnvironmentRecord extends AuditedEntity {

	@Column(nullable = false, unique = true, length = 40)
	private String code;

	@Column(nullable = false, length = 80)
	private String name;

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
}
