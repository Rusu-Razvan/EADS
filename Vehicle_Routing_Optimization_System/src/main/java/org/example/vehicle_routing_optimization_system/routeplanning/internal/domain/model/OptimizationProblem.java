package org.example.vehicle_routing_optimization_system.routeplanning.internal.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record OptimizationProblem(
        Long jobId,
        Point depot,
        List<Vehicle> vehicles,
        List<Delivery> deliveries
) {
    public OptimizationProblem {
        vehicles = vehicles == null ? null : Collections.unmodifiableList(new ArrayList<>(vehicles));
        deliveries = deliveries == null ? null : Collections.unmodifiableList(new ArrayList<>(deliveries));
    }

    public record Point(int x, int y) {
    }

    public record Vehicle(Long id, double capacity) {
    }

    public record Delivery(Long id, double quantity, int x, int y) {
    }
}
