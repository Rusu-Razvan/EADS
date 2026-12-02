package org.example.optimizationworker.messaging;

public record OptimizationAcknowledgmentEvent(
        Long jobId,
        String status,
        String message
) {}