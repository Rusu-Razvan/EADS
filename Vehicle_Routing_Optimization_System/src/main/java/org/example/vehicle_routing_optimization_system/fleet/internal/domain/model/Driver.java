package org.example.vehicle_routing_optimization_system.fleet.internal.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "drivers")
public class Driver {

    @OneToOne(mappedBy = "driver")
    private Vehicle vehicle;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "person_id", unique = true)
    private Long personId;

    protected Driver() {}

    public Driver(Long personId) {
        this.personId = java.util.Objects.requireNonNull(personId);
    }

    public Long getId() { return id; }
    public Long getPersonId() { return personId; }
    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
}