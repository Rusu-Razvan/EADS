package org.example.vehicle_routing_optimization_system.routeplanning.internal.infrastructure.messaging;

import java.util.List;

public record OptimizationRequestEvent(
        Long jobId,
        Long scenarioId,
        Point depot,
        List<VehicleData> vehicles,
        List<DeliveryData> deliveries
) {
    public record Point(int x, int y) {}

    public record VehicleData(
            Long id,
            double capacity
    ) {}

    public record DeliveryData(
            Long id,
            double quantity,
            int x,
            int y
    ) {}
}