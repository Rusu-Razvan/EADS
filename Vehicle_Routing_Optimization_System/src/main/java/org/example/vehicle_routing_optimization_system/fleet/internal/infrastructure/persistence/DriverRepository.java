package org.example.vehicle_routing_optimization_system.fleet.internal.infrastructure.persistence;

import org.example.vehicle_routing_optimization_system.fleet.internal.domain.model.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {
}