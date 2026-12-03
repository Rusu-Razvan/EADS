package org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.security;

import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryManagement;
import org.example.vehicle_routing_optimization_system.customers.api.CustomerManagement;
import org.example.vehicle_routing_optimization_system.identity.api.IdentityManagement;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("deliveryAuthorization")
public class DeliveryAuthorization {

    private final DeliveryManagement deliveryManagement;
    private final CustomerManagement customerManagement;
    private final IdentityManagement identityManagement;

    public DeliveryAuthorization(DeliveryManagement deliveryManagement,
                                 CustomerManagement customerManagement,
                                 IdentityManagement identityManagement) {
        this.deliveryManagement = deliveryManagement;
        this.customerManagement = customerManagement;
        this.identityManagement = identityManagement;
    }

    public boolean isOwner(Long deliveryId, Authentication authentication) {
        if (deliveryId == null || authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return deliveryManagement.findCustomerIdByDeliveryId(deliveryId)
                .flatMap(customerId -> identityManagement.findPersonIdByEmail(authentication.getName())
                        .map(personId -> customerManagement.isOwnedByPerson(customerId, personId)))
                .orElse(false);
    }
}
