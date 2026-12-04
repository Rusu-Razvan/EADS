package org.example.distanceestimator.controller;

import org.example.distanceestimator.dto.DistanceResponse;
import org.example.distanceestimator.service.DistanceEstimatorService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/distance")
public class DistanceController {

    private final DistanceEstimatorService distanceEstimatorService;

    public DistanceController(DistanceEstimatorService distanceEstimatorService) {
        this.distanceEstimatorService = distanceEstimatorService;
    }

    @GetMapping
    public DistanceResponse estimateDistance(
            @RequestParam int fromX,
            @RequestParam int fromY,
            @RequestParam int toX,
            @RequestParam int toY
    ) {
        double distance = distanceEstimatorService.estimateDistance(
                fromX,
                fromY,
                toX,
                toY
        );

        return new DistanceResponse(
                distance,
                "coordinate-units",
                "MANHATTAN"
        );
    }
}

