package org.opensv.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.opensv.domain.RequestLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RequestLogRepository extends JpaRepository<RequestLog, UUID> {

	Optional<RequestLog> findByEngineRequestId(String engineRequestId);

	@Query("""
			select r from RequestLog r
			left join fetch r.virtualService
			order by r.occurredAt desc
			""")
	List<RequestLog> findAllDetailed();

	@Query("""
			select r from RequestLog r
			left join fetch r.virtualService
			where r.virtualService.id = :serviceId
			order by r.occurredAt desc
			""")
	List<RequestLog> findByServiceId(@Param("serviceId") UUID serviceId);

	@Query("""
			select r from RequestLog r
			left join fetch r.virtualService
			where lower(r.requestUrl) like lower(concat('%', :q, '%'))
			   or lower(r.httpMethod) like lower(concat('%', :q, '%'))
			order by r.occurredAt desc
			""")
	List<RequestLog> searchByQuery(@Param("q") String q);

	@Query("""
			select r from RequestLog r
			left join fetch r.virtualService
			where r.virtualService.id = :serviceId
			  and (lower(r.requestUrl) like lower(concat('%', :q, '%'))
			       or lower(r.httpMethod) like lower(concat('%', :q, '%')))
			order by r.occurredAt desc
			""")
	List<RequestLog> searchByServiceAndQuery(@Param("serviceId") UUID serviceId, @Param("q") String q);
}
