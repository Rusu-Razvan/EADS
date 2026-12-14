
package org.example.optimizationworker;

import io.micrometer.core.instrument.MeterRegistry;
import org.example.optimizationworker.messaging.OptimizationRequestEvent;
import org.example.optimizationworker.service.VrpSolver;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.kafka.listener.auto-startup=false",
        "spring.kafka.admin.auto-create=false",
        "management.health.kafka.enabled=false"
})
@AutoConfigureMockMvc
class OptimizationWorkerApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VrpSolver vrpSolver;

    @Autowired
    private MeterRegistry meterRegistry;

    @Test
    void contextLoads() {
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
    void recordsAndExposesAnnotatedAlgorithmMetrics() throws Exception {
        OptimizationRequestEvent invalidRequest = new OptimizationRequestEvent(
                10L,
                20L,
                new OptimizationRequestEvent.Point(0, 0),
                List.of(new OptimizationRequestEvent.VehicleData(1L, 0)),
                List.of()
        );

        assertThrows(IllegalArgumentException.class, () -> vrpSolver.solve(invalidRequest));

        assertEquals(1.0, meterRegistry.get("optimization.algorithm.invocations")
                .counter().count());
        assertEquals(1, meterRegistry.get("optimization.algorithm.execution")
                .timer().count());

        mockMvc.perform(get("/actuator/metrics/optimization.algorithm.invocations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("optimization.algorithm.invocations"));
        mockMvc.perform(get("/actuator/metrics/optimization.algorithm.execution"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("optimization.algorithm.execution"));
    }

}
