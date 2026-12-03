package org.example.vehicle_routing_optimization_system.routeplanning;

import org.example.vehicle_routing_optimization_system.routeplanning.internal.domain.model.OptimizationProblem;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.domain.model.OptimizationSolution;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.domain.solver.VrpSolver;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VrpSolverTests {

    private final VrpSolver solver = new VrpSolver();

    @Test
    void assignsNearestDeliveriesWithoutExceedingVehicleCapacity() {
        OptimizationProblem problem = new OptimizationProblem(
                44L,
                new OptimizationProblem.Point(0, 0),
                List.of(new OptimizationProblem.Vehicle(5L, 10.0)),
                List.of(
                        new OptimizationProblem.Delivery(1L, 6.0, 2, 0),
                        new OptimizationProblem.Delivery(2L, 5.0, 1, 0),
                        new OptimizationProblem.Delivery(3L, 4.0, 3, 0)));

        OptimizationSolution solution = solver.solve(problem);

        assertEquals(44L, solution.jobId());
        assertEquals("COMPLETED", solution.status());
        assertEquals(List.of(2L, 3L), solution.routes().get(0).deliveryIds());
        assertEquals(List.of(1L), solution.unassignedDeliveryIds());
        assertEquals(9.0, solution.routes().get(0).totalLoad());
    }
}
