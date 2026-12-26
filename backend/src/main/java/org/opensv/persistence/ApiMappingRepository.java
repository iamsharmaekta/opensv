package org.opensv.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.opensv.domain.ApiMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ApiMappingRepository extends JpaRepository<ApiMapping, UUID> {

	@Query("""
			select m from ApiMapping m
			join fetch m.virtualService s
			join fetch s.project
			where (:serviceId is null or s.id = :serviceId)
			order by m.priority, m.urlPattern
			""")
	List<ApiMapping> search(@Param("serviceId") UUID serviceId);

	@Query("""
			select m from ApiMapping m
			join fetch m.virtualService s
			join fetch s.project
			where m.id = :id
			""")
	Optional<ApiMapping> findDetailedById(@Param("id") UUID id);

	@Query("""
			select m from ApiMapping m
			join fetch m.virtualService s
			join fetch s.project
			where s.id = :serviceId
			order by m.priority, m.urlPattern
			""")
	List<ApiMapping> findByVirtualServiceIdOrderByPriorityAscUrlPatternAsc(@Param("serviceId") UUID serviceId);
}
