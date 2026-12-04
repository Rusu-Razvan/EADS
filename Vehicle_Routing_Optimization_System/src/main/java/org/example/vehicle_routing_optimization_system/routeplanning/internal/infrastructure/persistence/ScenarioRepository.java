package org.example.vehicle_routing_optimization_system.routeplanning.internal.infrastructure.persistence;

import org.example.vehicle_routing_optimization_system.routeplanning.internal.domain.model.Scenario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ScenarioRepository extends JpaRepository<Scenario, Long> {
}