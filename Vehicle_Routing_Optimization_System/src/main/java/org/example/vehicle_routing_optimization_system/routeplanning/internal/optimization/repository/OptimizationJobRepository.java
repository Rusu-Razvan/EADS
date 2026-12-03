package org.example.vehicle_routing_optimization_system.routeplanning.internal.optimization.repository;

import org.example.vehicle_routing_optimization_system.routeplanning.internal.optimization.model.OptimizationJob;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OptimizationJobRepository
        extends JpaRepository<OptimizationJob, Long> {
}