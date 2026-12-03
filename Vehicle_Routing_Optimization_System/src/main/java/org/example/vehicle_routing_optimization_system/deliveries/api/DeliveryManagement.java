package org.example.vehicle_routing_optimization_system.deliveries.api;

import java.util.Optional;
import java.util.Collection;
import java.util.List;

public interface DeliveryManagement {
    Long createDelivery(CreateDeliveryCommand command);

    Optional<Long> findCustomerIdByDeliveryId(Long deliveryId);

    List<DeliveryPlanningData> getDeliveryPlanningData(Collection<Long> deliveryIds);
}
