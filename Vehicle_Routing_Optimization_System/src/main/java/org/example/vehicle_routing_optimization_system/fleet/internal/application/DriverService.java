package org.example.vehicle_routing_optimization_system.fleet.internal.application;

import org.example.vehicle_routing_optimization_system.fleet.api.DriverManagement;
import org.example.vehicle_routing_optimization_system.fleet.api.DriverProfile;
import org.example.vehicle_routing_optimization_system.fleet.internal.domain.model.Driver;
import org.example.vehicle_routing_optimization_system.fleet.internal.infrastructure.persistence.DriverRepository;
import org.example.vehicle_routing_optimization_system.persons.api.PersonDto;
import org.example.vehicle_routing_optimization_system.persons.api.PersonManagement;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DriverService implements DriverManagement {

    private final DriverRepository driverRepository;
    private final PersonManagement personManagement;

    public DriverService(DriverRepository driverRepository, PersonManagement personManagement) {
        this.driverRepository = driverRepository;
        this.personManagement = personManagement;
    }

    @Override
    @Transactional
    public DriverProfile createProfile(String name, String email, String phone) {
        PersonDto person = personManagement.createPerson(name, email, phone);
        Driver driver = driverRepository.save(new Driver(person.id()));
        return new DriverProfile(driver.getId(), person.id());
    }
}