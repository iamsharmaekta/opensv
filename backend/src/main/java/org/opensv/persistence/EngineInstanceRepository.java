package org.opensv.persistence;

import java.util.List;
import java.util.UUID;

import org.opensv.domain.EngineInstance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface EngineInstanceRepository extends JpaRepository<EngineInstance, UUID> {

	@Query("select i from EngineInstance i join fetch i.engine order by i.name")
	List<EngineInstance> findAllWithEngine();

	@Query("select i from EngineInstance i join fetch i.engine where i.id = :id")
	java.util.Optional<EngineInstance> findDetailedById(@org.springframework.data.repository.query.Param("id") UUID id);
}
