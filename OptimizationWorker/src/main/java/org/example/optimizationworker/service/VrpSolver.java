
package org.example.optimizationworker.service;

import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import org.example.optimizationworker.client.DistanceResponse;
import org.example.optimizationworker.client.DistanceServiceClient;
import org.example.optimizationworker.messaging.OptimizationRequestEvent;
import org.example.optimizationworker.messaging.OptimizationResultEvent;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class VrpSolver {

    private final DistanceServiceClient distanceServiceClient;

    public VrpSolver(DistanceServiceClient distanceServiceClient) {
        this.distanceServiceClient = distanceServiceClient;
    }

    @Counted(
            value = "optimization.algorithm.invocations",
            description = "Number of optimization algorithm invocations"
    )
    @Timed(
            value = "optimization.algorithm.execution",
            description = "Time spent executing the optimization algorithm"
    )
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

                    DistanceResponse response =
                            distanceServiceClient.estimateDistance(
                                    currentX,
                                    currentY,
                                    delivery.x(),
                                    delivery.y()
                            );

                    double distance = response.distance();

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
            DistanceResponse returnDistance =
                    distanceServiceClient.estimateDistance(
                            currentX,
                            currentY,
                            request.depot().x(),
                            request.depot().y()
                    );

            routeDistance += returnDistance.distance();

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
}