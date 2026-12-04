package org.example.vehicle_routing_optimization_system.routeplanning.internal.infrastructure.persistence;

import org.example.vehicle_routing_optimization_system.routeplanning.internal.domain.model.OptimizationJob;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OptimizationJobRepository
        extends JpaRepository<OptimizationJob, Long> {
}