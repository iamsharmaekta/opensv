package org.opensv.persistence;

import java.util.List;
import java.util.UUID;

import org.opensv.domain.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProjectRepository extends JpaRepository<Project, UUID> {

	@Query("""
			select p from Project p
			join fetch p.owner
			left join fetch p.team
			order by p.name
			""")
	List<Project> findAllDetailed();

	@Query("""
			select p from Project p
			join fetch p.owner
			left join fetch p.team
			where lower(p.name) like lower(concat('%', :q, '%'))
			order by p.name
			""")
	List<Project> search(@Param("q") String q);
}
