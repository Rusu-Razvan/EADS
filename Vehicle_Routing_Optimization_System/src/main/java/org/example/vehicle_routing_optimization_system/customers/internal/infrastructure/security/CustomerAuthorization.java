package org.example.vehicle_routing_optimization_system.customers.internal.infrastructure.security;

import org.example.vehicle_routing_optimization_system.customers.api.CustomerManagement;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("customerAuthorization")
public class CustomerAuthorization {

    private final CustomerManagement customerManagement;

    public CustomerAuthorization(CustomerManagement customerManagement) {
        this.customerManagement = customerManagement;
    }

    public boolean isOwner(Long customerId, Authentication authentication) {
        if (customerId == null || authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return authentication.getDetails() instanceof Long personId
                && customerManagement.isOwnedByPerson(customerId, personId);
    }
}
