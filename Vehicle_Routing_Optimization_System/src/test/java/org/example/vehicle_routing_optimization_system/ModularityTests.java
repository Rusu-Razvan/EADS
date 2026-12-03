package org.example.vehicle_routing_optimization_system;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTests {

    @Test
    void verifiesApplicationModuleStructure() {
        ApplicationModules.of(VehicleRoutingOptimizationSystemApplication.class).verify();
    }
}
