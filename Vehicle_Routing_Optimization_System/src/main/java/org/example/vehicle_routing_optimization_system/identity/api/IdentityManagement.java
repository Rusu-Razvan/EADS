package org.example.vehicle_routing_optimization_system.identity.api;

import java.util.Optional;

public interface IdentityManagement {
    Optional<Long> findPersonIdByEmail(String email);
}
