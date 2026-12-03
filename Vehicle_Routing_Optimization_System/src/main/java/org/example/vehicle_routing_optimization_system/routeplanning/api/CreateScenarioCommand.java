package org.example.vehicle_routing_optimization_system.routeplanning.api;

import java.util.Set;

public record CreateScenarioCommand(String name, Set<Long> vehicleIds, Set<Long> deliveryIds) {
}
