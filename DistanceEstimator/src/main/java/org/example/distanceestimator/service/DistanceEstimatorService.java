package org.example.distanceestimator.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class DistanceEstimatorService {

    private static final Logger logger = LoggerFactory.getLogger(DistanceEstimatorService.class);

    public double estimateDistance(
            int fromX,
            int fromY,
            int toX,
            int toY
    ) {
        long horizontalDistance = Math.abs((long) toX - fromX);
        long verticalDistance = Math.abs((long) toY - fromY);

        double distance = horizontalDistance + verticalDistance;
        logger.debug("Calculated Manhattan distance");
        return distance;
    }
}

