package org.example.vehicle_routing_optimization_system.deliveries;

import java.util.Optional;

public interface DeliveryManagement {
    Optional<Long> findCustomerIdByDeliveryId(Long deliveryId);
}
