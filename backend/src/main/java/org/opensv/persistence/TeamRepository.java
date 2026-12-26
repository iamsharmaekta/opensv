package org.opensv.persistence;

import java.util.UUID;

import org.opensv.domain.Team;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamRepository extends JpaRepository<Team, UUID> {
}
