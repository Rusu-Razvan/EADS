package org.example.vehicle_routing_optimization_system.customers.api;

import java.util.Optional;

public interface CustomerManagement {
    boolean hasCustomers();

    CustomerProfile createProfile(String name, String email, String phone, String address, Integer x, Integer y);

    Optional<Long> findCustomerIdByPersonId(Long personId);

    boolean isOwnedByPerson(Long customerId, Long personId);

    CustomerLocation getLocation(Long customerId);

    boolean existsById(Long customerId);
}
