package org.example.vehicle_routing_optimization_system.routeplanning.api;

public interface ScenarioManagement {
    Long createScenario(CreateScenarioCommand command);

    long countScenarios();
}
