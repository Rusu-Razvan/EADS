package org.example.vehicle_routing_optimization_system.deliveries.api;

import java.util.Collection;
import java.util.List;

public interface DeliveryManagement {
    Long createDelivery(CreateDeliveryCommand command);

    List<DeliveryPlanningData> getDeliveryPlanningData(Collection<Long> deliveryIds);
}
