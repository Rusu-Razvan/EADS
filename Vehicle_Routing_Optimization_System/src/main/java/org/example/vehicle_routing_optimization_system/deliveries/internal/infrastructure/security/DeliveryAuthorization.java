package org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.security;

import org.example.vehicle_routing_optimization_system.deliveries.DeliveryManagement;
import org.example.vehicle_routing_optimization_system.identity.internal.infrastructure.security.CustomerAuthorization;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("deliveryAuthorization")
public class DeliveryAuthorization {

    private final DeliveryManagement deliveryManagement;
    private final CustomerAuthorization customerAuthorization;

    public DeliveryAuthorization(DeliveryManagement deliveryManagement,
                                  CustomerAuthorization customerAuthorization) {
        this.deliveryManagement = deliveryManagement;
        this.customerAuthorization = customerAuthorization;
    }

    public boolean isOwner(Long deliveryId, Authentication authentication) {
        return deliveryManagement.findCustomerIdByDeliveryId(deliveryId)
                .map(customerId -> customerAuthorization.isOwner(customerId, authentication))
                .orElse(false);
    }
}
