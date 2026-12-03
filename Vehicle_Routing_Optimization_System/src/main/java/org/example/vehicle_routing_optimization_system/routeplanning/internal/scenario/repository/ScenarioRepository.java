package org.example.vehicle_routing_optimization_system.routeplanning.internal.scenario.repository;

import org.example.vehicle_routing_optimization_system.routeplanning.internal.scenario.model.Scenario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ScenarioRepository extends JpaRepository<Scenario, Long> {
}