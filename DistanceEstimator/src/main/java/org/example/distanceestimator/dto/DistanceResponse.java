package org.example.distanceestimator.dto;

public record DistanceResponse(
    double distance,
    String unit,
    String method
) {

}
