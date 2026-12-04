package org.example.vehicle_routing_optimization_system.deliveries.api;

import java.time.LocalDateTime;

public record CreateDeliveryCommand(
        Long customerId,
        double quantity,
        String notes,
        LocalDateTime timestamp
) {
}
