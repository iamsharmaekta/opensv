package org.opensv.persistence;

import java.util.UUID;

import org.opensv.domain.AuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditEventRepository extends JpaRepository<AuditEvent, UUID> {

	List<AuditEvent> findTop100ByOrderByOccurredAtDesc();
}
