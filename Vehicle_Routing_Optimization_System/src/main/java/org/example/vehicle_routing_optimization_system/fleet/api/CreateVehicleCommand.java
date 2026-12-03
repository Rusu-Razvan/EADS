package org.example.vehicle_routing_optimization_system.fleet.api;

public record CreateVehicleCommand(String name, double capacity, Long depotId) {
}
