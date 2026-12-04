package org.example.vehicle_routing_optimization_system.routeplanning.internal.domain.model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "scenarios")
public class Scenario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @ElementCollection
    @CollectionTable(name = "scenario_vehicles", joinColumns = @JoinColumn(name = "scenario_id"))
    @Column(name = "vehicle_id")
    private Set<Long> vehicleIds = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "scenario_deliveries", joinColumns = @JoinColumn(name = "scenario_id"))
    @Column(name = "delivery_id")
    private Set<Long> deliveryIds = new HashSet<>();

    public Scenario() {}
    public Scenario(Long id, String name, Set<Long> vehicleIds, Set<Long> deliveryIds) {
        this.id = id; this.name = name; this.vehicleIds = vehicleIds; this.deliveryIds = deliveryIds;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Set<Long> getVehicleIds() { return vehicleIds; }
    public void setVehicleIds(Set<Long> vehicleIds) { this.vehicleIds = vehicleIds; }
    public Set<Long> getDeliveryIds() { return deliveryIds; }
    public void setDeliveryIds(Set<Long> deliveryIds) { this.deliveryIds = deliveryIds; }
}