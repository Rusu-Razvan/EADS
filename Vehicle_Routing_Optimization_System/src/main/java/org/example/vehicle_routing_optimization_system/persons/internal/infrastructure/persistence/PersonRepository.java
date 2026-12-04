package org.example.vehicle_routing_optimization_system.persons.internal.infrastructure.persistence;

import org.example.vehicle_routing_optimization_system.persons.internal.domain.model.Person;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PersonRepository extends JpaRepository<Person, Long> {
    Optional<Person> findFirstByEmailOrderByIdAsc(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);
}
