package org.example.vehicle_routing_optimization_system.deliveries.api;

import java.time.Instant;

public record DeliveryCreated(
        Long deliveryId,
        Long customerId,
        double quantity,
        Instant createdAt
) {
}
