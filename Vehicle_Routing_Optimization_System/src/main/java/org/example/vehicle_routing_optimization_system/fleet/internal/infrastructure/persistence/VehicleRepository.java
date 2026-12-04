package org.example.vehicle_routing_optimization_system.fleet.internal.infrastructure.persistence;

import org.example.vehicle_routing_optimization_system.fleet.internal.domain.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findByAvailableTrue();
}