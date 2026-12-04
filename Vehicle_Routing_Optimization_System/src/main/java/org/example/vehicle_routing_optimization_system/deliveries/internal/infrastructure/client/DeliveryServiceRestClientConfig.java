package org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class DeliveryServiceRestClientConfig {

    @Bean
    public RestClient deliveryServiceRestClient(
            @Value("${delivery-service.base-url}") String baseUrl
    ) {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }
}
