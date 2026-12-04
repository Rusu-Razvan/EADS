package org.example.vehicle_routing_optimization_system.fleet.internal.infrastructure.persistence;

import org.example.vehicle_routing_optimization_system.fleet.internal.domain.model.Depot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DepotRepository extends JpaRepository<Depot, Long> {
}