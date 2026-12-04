package org.example.vehicle_routing_optimization_system.persons.api;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

public interface PersonManagement {
    PersonDto createPerson(String name, String email, String phone);

    PersonDto updatePerson(Long id, String name, String email, String phone);

    PersonDto getPerson(Long id);

    Map<Long, PersonDto> getPersons(Collection<Long> ids);

    Optional<PersonDto> findByEmail(String email);

    boolean existsByEmail(String email);
}
