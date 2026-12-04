package org.example.optimizationworker.client;

public record DistanceResponse(
        double distance,
        String unit,
        String method
) {
}
