package org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.client;

import org.example.vehicle_routing_optimization_system.deliveries.api.CreateDeliveryCommand;
import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryManagement;
import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryPlanningData;
import org.example.vehicle_routing_optimization_system.deliveries.internal.application.DeliveryCreationService;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Component
public class DeliveryManagementRestAdapter implements DeliveryManagement {

    private final DeliveryServiceClient deliveryServiceClient;
    private final DeliveryCreationService deliveryCreationService;

    public DeliveryManagementRestAdapter(
            DeliveryServiceClient deliveryServiceClient,
            DeliveryCreationService deliveryCreationService
    ) {
        this.deliveryServiceClient = deliveryServiceClient;
        this.deliveryCreationService = deliveryCreationService;
    }

    @Override
    public Long createDelivery(CreateDeliveryCommand command) {
        return deliveryCreationService.createDelivery(command).getId();
    }

    @Override
    public List<DeliveryPlanningData> getDeliveryPlanningData(Collection<Long> deliveryIds) {
        return deliveryServiceClient.getPlanningData(deliveryIds);
    }
}
