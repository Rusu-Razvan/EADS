package org.example.distanceestimator.controller;

import org.example.distanceestimator.service.DistanceEstimatorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class DistanceControllerTests {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        DistanceEstimatorService service = new DistanceEstimatorService();

        DistanceController controller = new DistanceController(service);

        mockMvc = standaloneSetup(controller).build();
    }

    @Test
    void shouldReturnManhattanDistance() throws Exception {

        mockMvc.perform(get("/api/distance")
                        .param("fromX", "0")
                        .param("fromY", "0")
                        .param("toX", "10")
                        .param("toY", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.distance").value(30.0))
                .andExpect(jsonPath("$.unit").value("coordinate-units"))
                .andExpect(jsonPath("$.method").value("MANHATTAN"));
    }

    @Test
    void shouldHandleNegativeCoordinates() throws Exception {

        mockMvc.perform(get("/api/distance")
                        .param("fromX", "-3")
                        .param("fromY", "-4")
                        .param("toX", "7")
                        .param("toY", "6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.distance").value(20.0));
    }

    @Test
    void shouldReturnBadRequestWhenParameterIsMissing() throws Exception {

        mockMvc.perform(get("/api/distance")
                        .param("fromX", "0")
                        .param("fromY", "0")
                        .param("toX", "10"))
                .andExpect(status().isBadRequest());
    }
}

