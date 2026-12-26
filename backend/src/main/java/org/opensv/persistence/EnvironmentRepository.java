package org.opensv.persistence;

import java.util.Optional;
import java.util.UUID;

import org.opensv.domain.EnvironmentRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnvironmentRepository extends JpaRepository<EnvironmentRecord, UUID> {

	Optional<EnvironmentRecord> findByCode(String code);
}
