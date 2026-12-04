package org.example.vehicle_routing_optimization_system;

import org.example.vehicle_routing_optimization_system.customers.api.CustomerLocation;
import org.example.vehicle_routing_optimization_system.customers.internal.application.CustomerService;
import org.example.vehicle_routing_optimization_system.customers.internal.domain.model.Coordinates;
import org.example.vehicle_routing_optimization_system.customers.internal.domain.model.Customer;
import org.example.vehicle_routing_optimization_system.customers.internal.infrastructure.persistence.CustomerRepository;
import org.example.vehicle_routing_optimization_system.persons.api.PersonDto;
import org.example.vehicle_routing_optimization_system.persons.api.PersonManagement;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class CustomerServiceBatchTests {

    @Test
    void loadsPeopleForCustomerListInOneBatch() {
        CustomerRepository customerRepository = mock(CustomerRepository.class);
        PersonManagement personManagement = mock(PersonManagement.class);
        Customer first = customer(1L, 11L, "First address", new Coordinates(1, 2));
        Customer second = customer(2L, 22L, "Second address", new Coordinates(3, 4));
        when(customerRepository.findAll()).thenReturn(List.of(first, second));
        when(personManagement.getPersons(List.of(11L, 22L))).thenReturn(Map.of(
                11L, new PersonDto(11L, "First", "first@example.test", null),
                22L, new PersonDto(22L, "Second", "second@example.test", null)));

        CustomerService customerService = new CustomerService(customerRepository, personManagement);

        assertEquals(List.of("First", "Second"), customerService.getAllCustomersDTO().stream()
                .map(dto -> dto.getName())
                .toList());
        verify(personManagement).getPersons(List.of(11L, 22L));
        verify(personManagement, never()).getPerson(anyLong());
    }

    @Test
    void loadsCustomerLocationsWithOneRepositoryCall() {
        CustomerRepository customerRepository = mock(CustomerRepository.class);
        PersonManagement personManagement = mock(PersonManagement.class);
        List<Customer> customers = List.of(
                customer(1L, 11L, "First address", new Coordinates(1, 2)),
                customer(2L, 22L, "Second address", new Coordinates(3, 4)));
        when(customerRepository.findAllById(List.of(1L, 2L))).thenReturn(customers);

        CustomerService customerService = new CustomerService(customerRepository, personManagement);

        assertEquals(Map.of(1L, new CustomerLocation(1, 2), 2L, new CustomerLocation(3, 4)),
                customerService.getLocations(List.of(1L, 2L)));
        verify(customerRepository).findAllById(List.of(1L, 2L));
    }

    private static Customer customer(Long id, Long personId, String address, Coordinates coordinates) {
        Customer customer = mock(Customer.class);
        when(customer.getId()).thenReturn(id);
        when(customer.getPersonId()).thenReturn(personId);
        when(customer.getAddress()).thenReturn(address);
        when(customer.getCoordinates()).thenReturn(coordinates);
        return customer;
    }
}
