
package org.example.optimizationworker.client;

import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
public class DistanceServiceClient {

    private static final Logger logger = LoggerFactory.getLogger(DistanceServiceClient.class);

    private final RestClient restClient;

    public DistanceServiceClient(RestClient distanceEstimatorRestClient) {
        this.restClient = distanceEstimatorRestClient;
    }

    @Retry(name = "distanceEstimator", fallbackMethod = "estimateLocally")
    public DistanceResponse estimateDistance(
            int fromX,
            int fromY,
            int toX,
            int toY
    ) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/distance")
                        .queryParam("fromX", fromX)
                        .queryParam("fromY", fromY)
                        .queryParam("toX", toX)
                        .queryParam("toY", toY)
                        .build()
                )
                .retrieve()
                .body(DistanceResponse.class);
    }

    private DistanceResponse estimateLocally(
            int fromX,
            int fromY,
            int toX,
            int toY,
            ResourceAccessException cause
    ) {
        return localFallback(fromX, fromY, toX, toY, cause);
    }

    private DistanceResponse estimateLocally(
            int fromX,
            int fromY,
            int toX,
            int toY,
            HttpServerErrorException cause
    ) {
        return localFallback(fromX, fromY, toX, toY, cause);
    }

    private DistanceResponse localFallback(
            int fromX,
            int fromY,
            int toX,
            int toY,
            Exception cause
    ) {
        logger.warn("DistanceEstimator unavailable; using local Manhattan fallback", cause);
        long distance = Math.abs((long) toX - fromX) + Math.abs((long) toY - fromY);
        return new DistanceResponse(distance, "coordinate-units", "MANHATTAN-LOCAL-FALLBACK");
    }
}
