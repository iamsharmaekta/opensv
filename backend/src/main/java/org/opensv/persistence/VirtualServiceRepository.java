package org.opensv.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.opensv.domain.ServiceStatus;
import org.opensv.domain.VirtualService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VirtualServiceRepository extends JpaRepository<VirtualService, UUID> {

	@Query("""
			select s from VirtualService s
			join fetch s.project
			join fetch s.environment
			join fetch s.engineInstance
			where (:projectId is null or s.project.id = :projectId)
			order by s.name
			""")
	List<VirtualService> search(@Param("projectId") UUID projectId);

	@Query("""
			select s from VirtualService s
			join fetch s.project
			join fetch s.environment
			join fetch s.engineInstance e
			join fetch e.engine
			where s.id = :id
			""")
	Optional<VirtualService> findDetailedById(@Param("id") UUID id);

	long countByStatus(ServiceStatus status);
}
