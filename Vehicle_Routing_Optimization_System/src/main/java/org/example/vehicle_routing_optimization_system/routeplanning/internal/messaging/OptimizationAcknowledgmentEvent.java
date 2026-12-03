package org.example.vehicle_routing_optimization_system.routeplanning.internal.messaging;

public record OptimizationAcknowledgmentEvent(
        Long jobId,
        String status,
        String message
) {}