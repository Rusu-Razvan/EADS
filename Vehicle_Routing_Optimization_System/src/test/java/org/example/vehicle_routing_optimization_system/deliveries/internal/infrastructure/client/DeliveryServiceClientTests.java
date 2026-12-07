package org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.client;

import org.example.vehicle_routing_optimization_system.deliveries.api.CreateDeliveryCommand;
import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryPlanningData;
import org.example.vehicle_routing_optimization_system.deliveries.internal.web.dto.DeliveryDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class DeliveryServiceClientTests {

    private static final String BASE_URL = "http://delivery-service.test";

    private MockRestServiceServer mockServer;
    private DeliveryServiceClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        mockServer = MockRestServiceServer.bindTo(builder).build();
        client = new DeliveryServiceClient(builder.build());
    }

    @Test
    void getsDeliveryAndDeserializesLocalDateTime() {
        mockServer.expect(requestTo(BASE_URL + "/api/deliveries/17"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {
                          "id": 17,
                          "quantity": 3.5,
                          "notes": "Fragile",
                          "timestamp": "2026-12-05T10:30:00",
                          "customerId": 42
                        }
                        """, MediaType.APPLICATION_JSON));

        DeliveryDTO delivery = client.getDeliveryById(17L);

        assertEquals(17L, delivery.getId());
        assertEquals(42L, delivery.getCustomerId());
        assertEquals(3.5, delivery.getQuantity());
        assertEquals(LocalDateTime.of(2026, 12, 5, 10, 30), delivery.getTimestamp());
        mockServer.verify();
    }

    @Test
    void listsAllDeliveriesAndFiltersByCustomerId() {
        mockServer.expect(requestTo(BASE_URL + "/api/deliveries"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        [{"id": 17, "quantity": 3.5, "timestamp": "2026-12-05T10:30:00", "customerId": 42}]
                        """, MediaType.APPLICATION_JSON));
        mockServer.expect(requestTo(BASE_URL + "/api/deliveries?customerId=42"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        [{"id": 17, "quantity": 3.5, "timestamp": "2026-12-05T10:30:00", "customerId": 42}]
                        """, MediaType.APPLICATION_JSON));

        assertEquals(17L, client.getAllDeliveries().get(0).getId());
        assertEquals(42L, client.getDeliveriesByCustomerId(42L).get(0).getCustomerId());
        mockServer.verify();
    }

    @Test
    void getsPlanningDataUsingCommaSeparatedIds() {
        mockServer.expect(requestTo(
                        BASE_URL + "/api/deliveries/planning-data?ids=17,18"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        [
                          {"id": 17, "quantity": 3.5, "customerId": 42},
                          {"id": 18, "quantity": 7.0, "customerId": 43}
                        ]
                        """, MediaType.APPLICATION_JSON));

        List<DeliveryPlanningData> planningData = client.getPlanningData(List.of(17L, 18L));

        assertEquals(List.of(
                new DeliveryPlanningData(17L, 3.5, 42L),
                new DeliveryPlanningData(18L, 7.0, 43L)), planningData);
        mockServer.verify();
    }

    @Test
    void createsAndUpdatesDeliveriesWithTheExpectedRequestBody() {
        CreateDeliveryCommand request = new CreateDeliveryCommand(
                42L,
                3.5,
                "Fragile",
                LocalDateTime.of(2026, 12, 5, 10, 30));
        String expectedBody = """
                {
                  "customerId": 42,
                  "quantity": 3.5,
                  "notes": "Fragile",
                  "timestamp": "2026-12-05T10:30:00"
                }
                """;
        String responseBody = """
                {
                  "id": 17,
                  "quantity": 3.5,
                  "notes": "Fragile",
                  "timestamp": "2026-12-05T10:30:00",
                  "customerId": 42
                }
                """;

        mockServer.expect(requestTo(BASE_URL + "/api/deliveries"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json(expectedBody))
                .andRespond(withSuccess(responseBody, MediaType.APPLICATION_JSON));
        mockServer.expect(requestTo(BASE_URL + "/api/deliveries/17"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(content().json(expectedBody))
                .andRespond(withSuccess(responseBody, MediaType.APPLICATION_JSON));

        assertEquals(17L, client.createDelivery(request).getId());
        assertEquals(17L, client.updateDelivery(17L, request).getId());
        mockServer.verify();
    }

    @Test
    void deletesDelivery() {
        mockServer.expect(requestTo(BASE_URL + "/api/deliveries/17"))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(org.springframework.http.HttpStatus.NO_CONTENT));

        client.deleteDelivery(17L);

        mockServer.verify();
    }

    @Test
    void keepsNotFoundAndConnectionErrorsDistinct() {
        mockServer.expect(requestTo(BASE_URL + "/api/deliveries/404"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(org.springframework.http.HttpStatus.NOT_FOUND));
        mockServer.expect(requestTo(BASE_URL + "/api/deliveries/503"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withException(new IOException("connection refused")));

        assertThrows(HttpClientErrorException.NotFound.class,
                () -> client.getDeliveryById(404L));
        assertThrows(ResourceAccessException.class,
                () -> client.getDeliveryById(503L));
        mockServer.verify();
    }

    @Test
    void returnsEmptyPlanningDataWithoutCallingRemoteServiceForNoIds() {
        assertEquals(List.of(), client.getPlanningData(List.of()));
        mockServer.verify();
    }
}
