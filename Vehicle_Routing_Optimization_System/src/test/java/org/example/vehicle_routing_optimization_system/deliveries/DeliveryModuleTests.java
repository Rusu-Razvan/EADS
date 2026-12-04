package org.example.vehicle_routing_optimization_system.deliveries;

import org.example.vehicle_routing_optimization_system.customers.api.CustomerManagement;
import org.example.vehicle_routing_optimization_system.customers.api.CustomerProfile;
import org.example.vehicle_routing_optimization_system.deliveries.api.CreateDeliveryCommand;
import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryCreated;
import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryManagement;
import org.example.vehicle_routing_optimization_system.deliveries.internal.domain.model.Delivery;
import org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.persistence.DeliveryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ApplicationModuleTest(mode = ApplicationModuleTest.BootstrapMode.ALL_DEPENDENCIES)
@ActiveProfiles("dev")
@RecordApplicationEvents
class DeliveryModuleTests {

    @Autowired
    private CustomerManagement customerManagement;

    @Autowired
    private DeliveryManagement deliveryManagement;

    @Autowired
    private DeliveryRepository deliveryRepository;

    @Autowired
    private ApplicationEvents applicationEvents;

    @Test
    void persistsDeliveryAndPublishesDeliveryCreatedFact() {
        CustomerProfile customer = customerManagement.createProfile(
                "Module Test Customer",
                "delivery-module@test.local",
                "0700000000",
                "Test address",
                3,
                7);

        Long deliveryId = deliveryManagement.createDelivery(new CreateDeliveryCommand(
                customer.id(), 125.0, "Test delivery", LocalDateTime.now().plusHours(1)));

        Delivery persisted = deliveryRepository.findById(deliveryId).orElseThrow();
        assertEquals(customer.id(), persisted.getCustomerId());
        assertEquals(125.0, persisted.getQuantity());

        List<DeliveryCreated> events = applicationEvents.stream(DeliveryCreated.class).toList();
        assertEquals(1, events.size());
        assertEquals(deliveryId, events.get(0).deliveryId());
        assertEquals(customer.id(), events.get(0).customerId());
        assertEquals(125.0, events.get(0).quantity());
        assertNotNull(events.get(0).createdAt());
    }
}
