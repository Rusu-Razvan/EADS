package org.example.optimizationworker;

import org.example.optimizationworker.messaging.OptimizationRequestEvent;
import org.example.optimizationworker.messaging.OptimizationResultEvent;
import org.example.optimizationworker.service.VrpSolver;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VrpSolverTests {

    private final VrpSolver solver = new VrpSolver();

    @Test
    void solvesWithCapacityAndNearestNeighborHeuristic() {
        OptimizationRequestEvent request = new OptimizationRequestEvent(
                10L,
                20L,
                new OptimizationRequestEvent.Point(0, 0),
                List.of(new OptimizationRequestEvent.VehicleData(1L, 5)),
                List.of(
                        new OptimizationRequestEvent.DeliveryData(101L, 3, 3, 4),
                        new OptimizationRequestEvent.DeliveryData(102L, 2, 3, 0)
                )
        );

        OptimizationResultEvent result = solver.solve(request);

        assertEquals("COMPLETED", result.status());
        assertEquals(1, result.routes().size());
        assertEquals(5, result.routes().getFirst().totalLoad());
        assertTrue(result.unassignedDeliveryIds().isEmpty());
    }
}
