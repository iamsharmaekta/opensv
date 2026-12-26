package org.opensv.catalogue;

import java.time.Instant;
import java.util.UUID;

import org.opensv.domain.AuditEvent;
import org.opensv.persistence.AuditEventRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

	private final AuditEventRepository auditEventRepository;

	public AuditService(AuditEventRepository auditEventRepository) {
		this.auditEventRepository = auditEventRepository;
	}

	public void record(String action, String resourceType, UUID resourceId, String detail) {
		AuditEvent event = new AuditEvent();
		event.setId(UUID.randomUUID());
		event.setActorEmail(currentActor());
		event.setAction(action);
		event.setResourceType(resourceType);
		event.setResourceId(resourceId);
		event.setDetail(detail);
		event.setOccurredAt(Instant.now());
		auditEventRepository.save(event);
	}

	private static String currentActor() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || authentication.getName() == null || "anonymousUser".equals(authentication.getName())) {
			return "local@opensv.dev";
		}
		return authentication.getName();
	}
}
