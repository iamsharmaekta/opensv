package org.opensv.persistence;

import java.util.List;
import java.util.UUID;

import org.opensv.domain.ApiSpecification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ApiSpecificationRepository extends JpaRepository<ApiSpecification, UUID> {

	@Query("select s from ApiSpecification s join fetch s.project order by s.name, s.versionLabel")
	List<ApiSpecification> findAllDetailed();
}
