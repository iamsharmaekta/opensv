package org.opensv.persistence;

import java.util.UUID;

import org.opensv.domain.Scenario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScenarioRepository extends JpaRepository<Scenario, UUID> {
}
