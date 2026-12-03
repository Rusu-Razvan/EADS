package org.example.vehicle_routing_optimization_system.identity.internal.application;

import org.example.vehicle_routing_optimization_system.identity.api.IdentityManagement;
import org.example.vehicle_routing_optimization_system.identity.internal.infrastructure.persistence.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class IdentityService implements IdentityManagement {

    private final UserRepository userRepository;

    public IdentityService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Long> findPersonIdByEmail(String email) {
        return userRepository.findByEmail(email).map(user -> user.getPersonId());
    }
}
