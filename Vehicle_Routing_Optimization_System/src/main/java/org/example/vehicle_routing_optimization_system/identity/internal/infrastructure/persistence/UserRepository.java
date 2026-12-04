package org.example.vehicle_routing_optimization_system.identity.internal.infrastructure.persistence;

import org.example.vehicle_routing_optimization_system.identity.internal.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}