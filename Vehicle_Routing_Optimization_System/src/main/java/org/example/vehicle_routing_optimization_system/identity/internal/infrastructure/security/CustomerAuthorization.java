package org.example.vehicle_routing_optimization_system.identity.internal.infrastructure.security;

import org.example.vehicle_routing_optimization_system.customers.api.CustomerManagement;
import org.example.vehicle_routing_optimization_system.identity.api.IdentityManagement;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("customerAuthorization")
public class CustomerAuthorization {

    private final IdentityManagement identityManagement;
    private final CustomerManagement customerManagement;

    public CustomerAuthorization(IdentityManagement identityManagement, CustomerManagement customerManagement) {
        this.identityManagement = identityManagement;
        this.customerManagement = customerManagement;
    }

    public boolean isOwner(Long customerId, Authentication authentication) {
        if (customerId == null || authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return identityManagement.findPersonIdByEmail(authentication.getName())
                .map(personId -> customerManagement.isOwnedByPerson(customerId, personId))
                .orElse(false);
    }
}
