package org.example.vehicle_routing_optimization_system.deliveries.internal.application;

import org.example.vehicle_routing_optimization_system.deliveries.api.CreateDeliveryCommand;
import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryCreated;
import org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.client.DeliveryServiceClient;
import org.example.vehicle_routing_optimization_system.deliveries.internal.web.dto.DeliveryDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Objects;

@Service
public class DeliveryCreationService {

    private static final Logger logger = LoggerFactory.getLogger(DeliveryCreationService.class);

    private final DeliveryServiceClient deliveryServiceClient;
    private final ApplicationEventPublisher eventPublisher;

    public DeliveryCreationService(
            DeliveryServiceClient deliveryServiceClient,
            ApplicationEventPublisher eventPublisher
    ) {
        this.deliveryServiceClient = deliveryServiceClient;
        this.eventPublisher = eventPublisher;
    }

    public DeliveryDTO createDelivery(CreateDeliveryCommand command) {
        DeliveryDTO created = Objects.requireNonNull(
                deliveryServiceClient.createDelivery(command),
                "DeliveryService returned an empty delivery response.");
        Long deliveryId = Objects.requireNonNull(
                created.getId(),
                "DeliveryService returned a delivery without an ID.");

        eventPublisher.publishEvent(new DeliveryCreated(
                deliveryId,
                created.getCustomerId(),
                created.getQuantity(),
                Instant.now()));
        logger.info("Created delivery {} through DeliveryService", deliveryId);
        return created;
    }
}
