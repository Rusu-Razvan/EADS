package org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.client;

import org.example.vehicle_routing_optimization_system.deliveries.api.CreateDeliveryCommand;
import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryPlanningData;
import org.example.vehicle_routing_optimization_system.deliveries.internal.web.dto.DeliveryDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class DeliveryServiceClient {

    private final RestClient restClient;

    public DeliveryServiceClient(
            @Qualifier("deliveryServiceRestClient") RestClient restClient
    ) {
        this.restClient = restClient;
    }

    public DeliveryDTO createDelivery(CreateDeliveryCommand request) {
        return restClient.post()
                .uri("/api/deliveries")
                .body(request)
                .retrieve()
                .body(DeliveryDTO.class);
    }

    public DeliveryDTO getDeliveryById(Long id) {
        return restClient.get()
                .uri("/api/deliveries/{id}", id)
                .retrieve()
                .body(DeliveryDTO.class);
    }

    public List<DeliveryDTO> getAllDeliveries() {
        DeliveryDTO[] deliveries = restClient.get()
                .uri("/api/deliveries")
                .retrieve()
                .body(DeliveryDTO[].class);
        return requireListBody(deliveries, "/api/deliveries");
    }

    public List<DeliveryDTO> getDeliveriesByCustomerId(Long customerId) {
        DeliveryDTO[] deliveries = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/deliveries")
                        .queryParam("customerId", customerId)
                        .build())
                .retrieve()
                .body(DeliveryDTO[].class);
        return requireListBody(deliveries, "/api/deliveries?customerId=" + customerId);
    }

    public List<DeliveryPlanningData> getPlanningData(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }

        String commaSeparatedIds = ids.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
        DeliveryPlanningData[] planningData = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/deliveries/planning-data")
                        .queryParam("ids", commaSeparatedIds)
                        .build())
                .retrieve()
                .body(DeliveryPlanningData[].class);
        return requireListBody(planningData, "/api/deliveries/planning-data");
    }

    public DeliveryDTO updateDelivery(Long id, CreateDeliveryCommand request) {
        return restClient.put()
                .uri("/api/deliveries/{id}", id)
                .body(request)
                .retrieve()
                .body(DeliveryDTO.class);
    }

    public void deleteDelivery(Long id) {
        restClient.delete()
                .uri("/api/deliveries/{id}", id)
                .retrieve()
                .toBodilessEntity();
    }

    private static <T> List<T> requireListBody(T[] responseBody, String endpoint) {
        return List.of(Objects.requireNonNull(
                responseBody,
                "DeliveryService returned an empty response body for " + endpoint));
    }
}
