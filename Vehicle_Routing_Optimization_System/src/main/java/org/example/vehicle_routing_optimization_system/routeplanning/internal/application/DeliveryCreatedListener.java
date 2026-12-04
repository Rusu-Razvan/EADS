package org.example.vehicle_routing_optimization_system.routeplanning.internal.application;

import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryCreated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
public class DeliveryCreatedListener {

    private static final Logger logger = LoggerFactory.getLogger(DeliveryCreatedListener.class);

    @ApplicationModuleListener
    public void onDeliveryCreated(DeliveryCreated event) {
        logger.info("Delivery {} is available for route planning", event.deliveryId());
    }
}
