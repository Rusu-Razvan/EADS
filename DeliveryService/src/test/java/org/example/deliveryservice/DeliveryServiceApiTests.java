package org.example.deliveryservice;

import org.example.deliveryservice.entity.Delivery;
import org.example.deliveryservice.repository.DeliveryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:delivery-service-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class DeliveryServiceApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DeliveryRepository deliveryRepository;

    @BeforeEach
    void clearDeliveries() {
        deliveryRepository.deleteAll();
    }

    @Test
    void actuatorExposesHealthAndMetrics() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/actuator/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.names").isArray())
                .andExpect(jsonPath("$.names").isNotEmpty());
    }

    @Test
    void createsDeliveryAndPersistsIt() throws Exception {
        mockMvc.perform(post("/api/deliveries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": 42,
                                  "quantity": 125.5,
                                  "notes": "Fragile",
                                  "timestamp": "2026-12-05T10:30:00"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.customerId").value(42))
                .andExpect(jsonPath("$.quantity").value(125.5))
                .andExpect(jsonPath("$.notes").value("Fragile"));

        assertEquals(1, deliveryRepository.count());
    }

    @Test
    void getsDeliveryById() throws Exception {
        Delivery saved = deliveryRepository.save(new Delivery(
                75.0,
                "Pallet",
                LocalDateTime.of(2026, 12, 5, 11, 0),
                43L));

        mockMvc.perform(get("/api/deliveries/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId()))
                .andExpect(jsonPath("$.quantity").value(75.0))
                .andExpect(jsonPath("$.customerId").value(43));
    }

    @Test
    void getsAllDeliveriesOrFiltersByCustomerId() throws Exception {
        Delivery first = deliveryRepository.save(new Delivery(
                10.0,
                "First",
                LocalDateTime.of(2026, 12, 5, 9, 0),
                51L));
        Delivery second = deliveryRepository.save(new Delivery(
                20.0,
                "Second",
                LocalDateTime.of(2026, 12, 5, 10, 0),
                52L));

        mockMvc.perform(get("/api/deliveries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id").value(containsInAnyOrder(
                        first.getId().intValue(),
                        second.getId().intValue())));

        mockMvc.perform(get("/api/deliveries").param("customerId", "51"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id").value(contains(first.getId().intValue())))
                .andExpect(jsonPath("$[*].customerId").value(contains(51)));
    }

    @Test
    void returnsPlanningDataForMultipleDeliveryIds() throws Exception {
        Delivery first = deliveryRepository.save(new Delivery(
                12.5,
                "First",
                LocalDateTime.of(2026, 12, 5, 12, 0),
                101L));
        Delivery second = deliveryRepository.save(new Delivery(
                20.0,
                "Second",
                LocalDateTime.of(2026, 12, 5, 13, 0),
                102L));

        mockMvc.perform(get("/api/deliveries/planning-data")
                        .param("ids", first.getId() + "," + second.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id").value(containsInAnyOrder(
                        first.getId().intValue(),
                        second.getId().intValue())))
                .andExpect(jsonPath("$[?(@.id == " + first.getId() + ")].quantity")
                        .value(contains(12.5)))
                .andExpect(jsonPath("$[?(@.id == " + first.getId() + ")].customerId")
                        .value(contains(101)))
                .andExpect(jsonPath("$[?(@.id == " + second.getId() + ")].quantity")
                        .value(contains(20.0)))
                .andExpect(jsonPath("$[?(@.id == " + second.getId() + ")].customerId")
                        .value(contains(102)));
    }

    @Test
    void updatesDeliveryFieldsUsingThePathId() throws Exception {
        Delivery saved = deliveryRepository.save(new Delivery(
                40.0,
                "Before update",
                LocalDateTime.of(2026, 12, 5, 14, 0),
                104L));

        mockMvc.perform(put("/api/deliveries/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": 105,
                                  "quantity": 55.0,
                                  "notes": "Updated",
                                  "timestamp": "2026-12-06T15:30:00"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId()))
                .andExpect(jsonPath("$.customerId").value(105))
                .andExpect(jsonPath("$.quantity").value(55.0))
                .andExpect(jsonPath("$.notes").value("Updated"))
                .andExpect(jsonPath("$.timestamp").value("2026-12-06T15:30:00"));

        Delivery updated = deliveryRepository.findById(saved.getId()).orElseThrow();
        assertEquals(105L, updated.getCustomerId());
        assertEquals(55.0, updated.getQuantity());
        assertEquals("Updated", updated.getNotes());
        assertEquals(LocalDateTime.of(2026, 12, 6, 15, 30), updated.getTimestamp());

        mockMvc.perform(put("/api/deliveries/{id}", 999999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": 105,
                                  "quantity": 55.0,
                                  "notes": "Updated",
                                  "timestamp": "2026-12-06T15:30:00"
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void deletesDeliveryAndReturnsNotFoundForMissingDelivery() throws Exception {
        Delivery saved = deliveryRepository.save(new Delivery(
                40.0,
                null,
                LocalDateTime.of(2026, 12, 5, 14, 0),
                104L));

        mockMvc.perform(delete("/api/deliveries/{id}", saved.getId()))
                .andExpect(status().isNoContent());

        assertFalse(deliveryRepository.existsById(saved.getId()));

        mockMvc.perform(get("/api/deliveries/{id}", saved.getId()))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/deliveries/{id}", saved.getId()))
                .andExpect(status().isNotFound());
    }
}
