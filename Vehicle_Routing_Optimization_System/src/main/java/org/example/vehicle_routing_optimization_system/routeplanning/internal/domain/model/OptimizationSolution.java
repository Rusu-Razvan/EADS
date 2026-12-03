package org.example.vehicle_routing_optimization_system.routeplanning.internal.domain.model;

import java.util.List;

public record OptimizationSolution(
        Long jobId,
        String status,
        List<Route> routes,
        List<Long> unassignedDeliveryIds,
        double totalDistance,
        String errorMessage
) {
    public OptimizationSolution {
        routes = List.copyOf(routes);
        unassignedDeliveryIds = List.copyOf(unassignedDeliveryIds);
    }

    public record Route(
            Long vehicleId,
            List<Long> deliveryIds,
            double totalLoad,
            double totalDistance
    ) {
        public Route {
            deliveryIds = List.copyOf(deliveryIds);
        }
    }
}
