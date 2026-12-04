package org.example.vehicle_routing_optimization_system.customers.internal.infrastructure.persistence;

import org.example.vehicle_routing_optimization_system.customers.internal.domain.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByPersonId(Long personId);

    @Query("SELECT c FROM Customer c WHERE c.address LIKE %:keyword%")
    List<Customer> searchByAddressKeyword(@Param("keyword") String keyword);

}