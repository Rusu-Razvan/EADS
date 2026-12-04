package org.example.distanceestimator.service;

import org.springframework.stereotype.Service;

@Service
public class DistanceEstimatorService {

    public double estimateDistance(
            int fromX,
            int fromY,
            int toX,
            int toY
    ) {
        long horizontalDistance = Math.abs((long) toX - fromX);
        long verticalDistance = Math.abs((long) toY - fromY);

        return horizontalDistance + verticalDistance;
    }
}

