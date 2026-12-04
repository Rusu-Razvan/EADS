package org.example.vehicle_routing_optimization_system.deliveries;

import org.example.vehicle_routing_optimization_system.customers.api.CustomerManagement;
import org.example.vehicle_routing_optimization_system.customers.api.CustomerProfile;
import org.example.vehicle_routing_optimization_system.deliveries.api.CreateDeliveryCommand;
import org.example.vehicle_routing_optimization_system.deliveries.internal.application.DeliveryService;
import org.example.vehicle_routing_optimization_system.deliveries.internal.domain.model.Delivery;
import org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.persistence.DeliveryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ApplicationModuleTest(mode = ApplicationModuleTest.BootstrapMode.ALL_DEPENDENCIES)
@ActiveProfiles("dev")
class DeliveryModuleTests {

    @Autowired
    private CustomerManagement customerManagement;

    @Autowired
    private DeliveryService deliveryService;

    @Autowired
    private DeliveryRepository deliveryRepository;

    @Test
    void legacyServicePersistsDeliveryLocally() {
        CustomerProfile customer = customerManagement.createProfile(
                "Module Test Customer",
                "delivery-module@test.local",
                "0700000000",
                "Test address",
                3,
                7);

        Long deliveryId = deliveryService.createDelivery(new CreateDeliveryCommand(
                customer.id(), 125.0, "Test delivery", LocalDateTime.now().plusHours(1)));

        Delivery persisted = deliveryRepository.findById(deliveryId).orElseThrow();
        assertEquals(customer.id(), persisted.getCustomerId());
        assertEquals(125.0, persisted.getQuantity());
    }
}
