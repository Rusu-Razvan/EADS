package org.example.vehicle_routing_optimization_system.persons.internal.application;

import org.example.vehicle_routing_optimization_system.exception.ResourceNotFoundException;
import org.example.vehicle_routing_optimization_system.persons.api.PersonDto;
import org.example.vehicle_routing_optimization_system.persons.api.PersonManagement;
import org.example.vehicle_routing_optimization_system.persons.internal.domain.model.Person;
import org.example.vehicle_routing_optimization_system.persons.internal.infrastructure.persistence.PersonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PersonService implements PersonManagement {

    private final PersonRepository personRepository;

    public PersonService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @Override
    @Transactional
    public PersonDto createPerson(String name, String email, String phone) {
        if (personRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Emailul este deja folosit!");
        }
        return toDto(personRepository.save(new Person(name, email, phone)));
    }

    @Override
    @Transactional
    public PersonDto updatePerson(Long id, String name, String email, String phone) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Persoana cu ID-ul " + id + " nu a fost găsită."));
        if (personRepository.existsByEmailAndIdNot(email, id)) {
            throw new IllegalArgumentException("Emailul este deja folosit!");
        }
        person.updatePersonalDetails(name, email, phone);
        return toDto(personRepository.save(person));
    }

    @Override
    @Transactional(readOnly = true)
    public PersonDto getPerson(Long id) {
        return personRepository.findById(id)
                .map(PersonService::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Persoana cu ID-ul " + id + " nu a fost găsită."));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, PersonDto> getPersons(Collection<Long> ids) {
        return personRepository.findAllById(ids).stream()
                .map(PersonService::toDto)
                .collect(Collectors.toMap(PersonDto::id, Function.identity()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PersonDto> findByEmail(String email) {
        return personRepository.findFirstByEmailOrderByIdAsc(email).map(PersonService::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return personRepository.existsByEmail(email);
    }

    private static PersonDto toDto(Person person) {
        return new PersonDto(person.getId(), person.getName(), person.getEmail(), person.getPhone());
    }
}
