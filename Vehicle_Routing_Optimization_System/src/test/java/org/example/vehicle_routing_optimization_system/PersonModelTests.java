package org.example.vehicle_routing_optimization_system;

import org.example.vehicle_routing_optimization_system.customers.internal.domain.model.Coordinates;
import org.example.vehicle_routing_optimization_system.customers.internal.domain.model.Customer;
import org.example.vehicle_routing_optimization_system.fleet.internal.domain.model.Driver;
import org.example.vehicle_routing_optimization_system.persons.internal.domain.model.Person;
import jakarta.persistence.Entity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PersonModelTests {

    @Test
    void personIsIndependentAndProfilesDoNotInheritFromIt() {
        assertTrue(Person.class.isAnnotationPresent(Entity.class));
        assertFalse(Person.class.isAssignableFrom(Customer.class));
        assertFalse(Person.class.isAssignableFrom(Driver.class));
    }

    @Test
    void customerCoordinatesUseValueEquality() {
        assertEquals(new Coordinates(12, 34), new Coordinates(12, 34));
        assertEquals(new Coordinates(12, 34).hashCode(), new Coordinates(12, 34).hashCode());
    }
}
