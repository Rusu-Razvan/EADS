package org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.security;

import org.example.vehicle_routing_optimization_system.customers.api.CustomerManagement;
import org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.client.DeliveryServiceClient;
import org.example.vehicle_routing_optimization_system.deliveries.internal.web.dto.DeliveryDTO;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

@Component("deliveryAuthorization")
public class DeliveryAuthorization {

    private final DeliveryServiceClient deliveryServiceClient;
    private final CustomerManagement customerManagement;

    public DeliveryAuthorization(DeliveryServiceClient deliveryServiceClient,
                                 CustomerManagement customerManagement) {
        this.deliveryServiceClient = deliveryServiceClient;
        this.customerManagement = customerManagement;
    }

    public boolean isOwner(Long deliveryId, Authentication authentication) {
        if (deliveryId == null || authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        Long personId = getPersonId(authentication);
        if (personId == null) {
            return false;
        }

        DeliveryDTO delivery;
        try {
            delivery = deliveryServiceClient.getDeliveryById(deliveryId);
        } catch (HttpClientErrorException.NotFound exception) {
            return false;
        }
        return delivery != null
                && delivery.getCustomerId() != null
                && customerManagement.isOwnedByPerson(delivery.getCustomerId(), personId);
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
