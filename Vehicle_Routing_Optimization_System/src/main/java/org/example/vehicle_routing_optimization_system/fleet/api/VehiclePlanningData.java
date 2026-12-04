package org.example.vehicle_routing_optimization_system.fleet.api;

public record VehiclePlanningData(
        Long id,
        double capacity,
        boolean available,
        Long depotId,
        Integer depotX,
        Integer depotY
) {
}
