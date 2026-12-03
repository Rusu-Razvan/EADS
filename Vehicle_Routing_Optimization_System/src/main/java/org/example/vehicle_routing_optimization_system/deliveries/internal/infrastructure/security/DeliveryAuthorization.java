package org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.security;

import org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.persistence.DeliveryRepository;
import org.example.vehicle_routing_optimization_system.deliveries.internal.domain.model.Delivery;
import org.example.vehicle_routing_optimization_system.customers.api.CustomerManagement;
import org.example.vehicle_routing_optimization_system.identity.api.IdentityManagement;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("deliveryAuthorization")
public class DeliveryAuthorization {

    private final DeliveryRepository deliveryRepository;
    private final CustomerManagement customerManagement;
    private final IdentityManagement identityManagement;

    public DeliveryAuthorization(DeliveryRepository deliveryRepository,
                                 CustomerManagement customerManagement,
                                 IdentityManagement identityManagement) {
        this.deliveryRepository = deliveryRepository;
        this.customerManagement = customerManagement;
        this.identityManagement = identityManagement;
    }

    public boolean isOwner(Long deliveryId, Authentication authentication) {
        if (deliveryId == null || authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return deliveryRepository.findById(deliveryId).map(Delivery::getCustomerId)
                .flatMap(customerId -> identityManagement.findPersonIdByEmail(authentication.getName())
                        .map(personId -> customerManagement.isOwnedByPerson(customerId, personId)))
                .orElse(false);
    }
}
