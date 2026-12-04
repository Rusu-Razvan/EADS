
package org.example.optimizationworker.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class DistanceServiceClient {

    private final RestClient restClient;

    public DistanceServiceClient(RestClient distanceEstimatorRestClient) {
        this.restClient = distanceEstimatorRestClient;
    }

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
}
