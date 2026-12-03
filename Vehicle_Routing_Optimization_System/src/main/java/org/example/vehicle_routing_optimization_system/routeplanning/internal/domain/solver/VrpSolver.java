package org.example.vehicle_routing_optimization_system.routeplanning.internal.domain.solver;

import org.example.vehicle_routing_optimization_system.routeplanning.internal.infrastructure.messaging.OptimizationRequestEvent;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.infrastructure.messaging.OptimizationResultEvent;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class VrpSolver {

    public OptimizationResultEvent solve(
            OptimizationRequestEvent request
    ) {

        if (request.jobId() == null
                || request.depot() == null
                || request.vehicles() == null
                || request.deliveries() == null) {
            throw new IllegalArgumentException("Invalid optimization request");
        }

        for (var vehicle : request.vehicles()) {
            if (vehicle.capacity() <= 0) {
                throw new IllegalArgumentException("Vehicle capacity must be positive");
            }
        }

        for (var delivery : request.deliveries()) {
            if (delivery.quantity() <= 0) {
                throw new IllegalArgumentException("Delivery quantity must be positive");
            }
        }

        Set<Long> visitedDeliveries = new HashSet<>();

        List<OptimizationResultEvent.RouteData> routes =
                new ArrayList<>();

        double totalDistance = 0;

        for (OptimizationRequestEvent.VehicleData vehicle
                : request.vehicles()) {

            int currentX = request.depot().x();
            int currentY = request.depot().y();

            double remainingCapacity = vehicle.capacity();
            double totalLoad = 0;
            double routeDistance = 0;

            List<Long> routeDeliveries = new ArrayList<>();

            while (true) {
                OptimizationRequestEvent.DeliveryData nearest = null;
                double nearestDistance = Double.MAX_VALUE;

                for (OptimizationRequestEvent.DeliveryData delivery
                        : request.deliveries()) {

                    if (visitedDeliveries.contains(delivery.id())) {
                        continue;
                    }

                    if (delivery.quantity() > remainingCapacity) {
                        continue;
                    }

                    double distance = distance(
                            currentX,
                            currentY,
                            delivery.x(),
                            delivery.y()
                    );

                    if (distance < nearestDistance) {
                        nearestDistance = distance;
                        nearest = delivery;
                    }
                }

                // No more deliveries fit in this vehicle.
                if (nearest == null) {
                    break;
                }

                routeDeliveries.add(nearest.id());
                visitedDeliveries.add(nearest.id());

                remainingCapacity -= nearest.quantity();
                totalLoad += nearest.quantity();

                routeDistance += nearestDistance;

                currentX = nearest.x();
                currentY = nearest.y();
            }

            // Return to the depot.
            routeDistance += distance(
                    currentX,
                    currentY,
                    request.depot().x(),
                    request.depot().y()
            );

            if (!routeDeliveries.isEmpty()) {
                routes.add(
                        new OptimizationResultEvent.RouteData(
                                vehicle.id(),
                                routeDeliveries,
                                totalLoad,
                                routeDistance
                        )
                );

                totalDistance += routeDistance;
            }
        }

        List<Long> unassignedDeliveries = request.deliveries()
                .stream()
                .filter(d -> !visitedDeliveries.contains(d.id()))
                .map(OptimizationRequestEvent.DeliveryData::id)
                .toList();

        return new OptimizationResultEvent(
                request.jobId(),
                "COMPLETED",
                routes,
                unassignedDeliveries,
                totalDistance,
                null
        );
    }

    private double distance(
            int x1,
            int y1,
            int x2,
            int y2
    ) {
        int dx = x2 - x1;
        int dy = y2 - y1;

        return Math.sqrt(dx * dx + dy * dy);
    }
}