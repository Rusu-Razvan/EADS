package org.example.vehicle_routing_optimization_system.deliveries.internal.application;

import org.example.vehicle_routing_optimization_system.deliveries.api.CreateDeliveryCommand;
import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryCreated;
import org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.client.DeliveryServiceClient;
import org.example.vehicle_routing_optimization_system.deliveries.internal.web.dto.DeliveryDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.client.ResourceAccessException;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DeliveryCreationServiceTests {

    private DeliveryServiceClient deliveryServiceClient;
    private ApplicationEventPublisher eventPublisher;
    private DeliveryCreationService deliveryCreationService;

    @BeforeEach
    void setUp() {
        deliveryServiceClient = mock(DeliveryServiceClient.class);
        eventPublisher = mock(ApplicationEventPublisher.class);
        deliveryCreationService = new DeliveryCreationService(deliveryServiceClient, eventPublisher);
    }

    @Test
    void publishesCreatedEventAfterSuccessfulRemoteCreation() {
        CreateDeliveryCommand command = command();
        DeliveryDTO remoteResponse = new DeliveryDTO();
        remoteResponse.setId(17L);
        remoteResponse.setCustomerId(42L);
        remoteResponse.setQuantity(3.5);
        when(deliveryServiceClient.createDelivery(command)).thenReturn(remoteResponse);

        assertEquals(remoteResponse, deliveryCreationService.createDelivery(command));

        ArgumentCaptor<DeliveryCreated> eventCaptor = ArgumentCaptor.forClass(DeliveryCreated.class);
        InOrder callOrder = inOrder(deliveryServiceClient, eventPublisher);
        callOrder.verify(deliveryServiceClient).createDelivery(command);
        callOrder.verify(eventPublisher).publishEvent(eventCaptor.capture());

        DeliveryCreated event = eventCaptor.getValue();
        assertEquals(17L, event.deliveryId());
        assertEquals(42L, event.customerId());
        assertEquals(3.5, event.quantity());
        assertNotNull(event.createdAt());
    }

    @Test
    void doesNotPublishEventWhenRemoteCreationFails() {
        CreateDeliveryCommand command = command();
        when(deliveryServiceClient.createDelivery(command))
                .thenThrow(new ResourceAccessException("DeliveryService unavailable"));

        assertThrows(ResourceAccessException.class,
                () -> deliveryCreationService.createDelivery(command));

        verifyNoInteractions(eventPublisher);
    }

    private static CreateDeliveryCommand command() {
        return new CreateDeliveryCommand(
                42L,
                3.5,
                "Fragile",
                LocalDateTime.of(2026, 12, 5, 10, 30));
    }
}
