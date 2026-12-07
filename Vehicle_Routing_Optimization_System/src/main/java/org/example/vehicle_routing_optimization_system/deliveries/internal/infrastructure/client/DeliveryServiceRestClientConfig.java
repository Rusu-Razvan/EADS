package org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class DeliveryServiceRestClientConfig {

    @Bean
    public RestClient deliveryServiceRestClient(
            @Value("${delivery-service.base-url}") String baseUrl,
            @Value("${delivery-service.client.connect-timeout:1s}") Duration connectTimeout,
            @Value("${delivery-service.client.read-timeout:2s}") Duration readTimeout
    ) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(readTimeout);

        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }
}
