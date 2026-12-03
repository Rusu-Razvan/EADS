package org.example.vehicle_routing_optimization_system.customers.internal.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "person_id", unique = true)
    private Long personId;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    @Embedded
    private Coordinates coordinates;

    protected Customer() {}

    public Customer(Long personId, String address, Coordinates coordinates) {
        this.personId = java.util.Objects.requireNonNull(personId);
        this.address = address;
        this.coordinates = coordinates;
    }

    public Long getId() { return id; }
    public Long getPersonId() { return personId; }
    public void setPersonId(Long personId) { this.personId = personId; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public Coordinates getCoordinates() { return coordinates; }
    public void setCoordinates(Coordinates coordinates) { this.coordinates = coordinates; }
}