package org.example.optimizationworker.messaging;

import java.util.List;

public record OptimizationResultEvent(
        Long jobId,
        String status,
        List<RouteData> routes,
        List<Long> unassignedDeliveryIds,
        double totalDistance,
        String errorMessage
) {
    public record RouteData(
            Long vehicleId,
            List<Long> deliveryIds,
            double totalLoad,
            double totalDistance
    ) {}
}