package org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.security;

import org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.persistence.DeliveryRepository;
import org.example.vehicle_routing_optimization_system.deliveries.internal.domain.model.Delivery;
import org.example.vehicle_routing_optimization_system.customers.api.CustomerManagement;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("deliveryAuthorization")
public class DeliveryAuthorization {

    private final DeliveryRepository deliveryRepository;
    private final CustomerManagement customerManagement;

    public DeliveryAuthorization(DeliveryRepository deliveryRepository,
                                 CustomerManagement customerManagement) {
        this.deliveryRepository = deliveryRepository;
        this.customerManagement = customerManagement;
    }

    public boolean isOwner(Long deliveryId, Authentication authentication) {
        if (deliveryId == null || authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        Long personId = getPersonId(authentication);
        return personId != null && deliveryRepository.findById(deliveryId)
                .map(Delivery::getCustomerId)
                .map(customerId -> customerManagement.isOwnedByPerson(customerId, personId))
                .orElse(false);
    }

    public boolean isCustomerOwner(Long customerId, Authentication authentication) {
        if (customerId == null || authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        Long personId = getPersonId(authentication);
        return personId != null && customerManagement.isOwnedByPerson(customerId, personId);
    }

    private Long getPersonId(Authentication authentication) {
        return authentication.getDetails() instanceof Long personId ? personId : null;
    }
}
