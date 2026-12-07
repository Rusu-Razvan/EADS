package org.example.vehicle_routing_optimization_system.deliveries;

import org.example.vehicle_routing_optimization_system.deliveries.api.CreateDeliveryCommand;
import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryCreated;
import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryManagement;
import org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.client.DeliveryServiceClient;
import org.example.vehicle_routing_optimization_system.deliveries.internal.web.dto.DeliveryDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ApplicationModuleTest(mode = ApplicationModuleTest.BootstrapMode.ALL_DEPENDENCIES)
@ActiveProfiles("dev")
@RecordApplicationEvents
class DeliveryModuleTests {

    @Autowired
    private DeliveryManagement deliveryManagement;

    @Autowired
    private ApplicationEvents applicationEvents;

    @MockitoBean
    private DeliveryServiceClient deliveryServiceClient;

    @Test
    void createDeliveryPublishesDeliveryCreatedEvent() {
        Long deliveryId = 42L;
        Long customerId = 7L;
        double quantity = 125.0;
        CreateDeliveryCommand command = new CreateDeliveryCommand(
                customerId, quantity, "Test delivery", LocalDateTime.now().plusHours(1));
        DeliveryDTO response = new DeliveryDTO();
        response.setId(deliveryId);
        response.setCustomerId(customerId);
        response.setQuantity(quantity);
        response.setNotes(command.notes());
        response.setTimestamp(command.timestamp());
        when(deliveryServiceClient.createDelivery(command)).thenReturn(response);

        assertEquals(deliveryId, deliveryManagement.createDelivery(command));

        List<DeliveryCreated> events = applicationEvents.stream(DeliveryCreated.class).toList();
        assertEquals(1, events.size());
        DeliveryCreated event = events.get(0);
        assertEquals(deliveryId, event.deliveryId());
        assertEquals(customerId, event.customerId());
        assertEquals(quantity, event.quantity());
        assertNotNull(event.createdAt());
    }
}
