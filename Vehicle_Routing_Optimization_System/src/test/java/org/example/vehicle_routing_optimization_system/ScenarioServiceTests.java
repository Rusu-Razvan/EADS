package org.example.vehicle_routing_optimization_system;

import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryManagement;
import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryPlanningData;
import org.example.vehicle_routing_optimization_system.exception.ResourceNotFoundException;
import org.example.vehicle_routing_optimization_system.fleet.api.FleetManagement;
import org.example.vehicle_routing_optimization_system.fleet.api.VehiclePlanningData;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.web.dto.ScenarioDTO;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.domain.model.Scenario;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.infrastructure.persistence.ScenarioRepository;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.application.ScenarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ScenarioServiceTests {

    private ScenarioRepository scenarioRepository;
    private FleetManagement fleetManagement;
    private DeliveryManagement deliveryManagement;
    private ScenarioService scenarioService;

    @BeforeEach
    void setUp() {
        scenarioRepository = mock(ScenarioRepository.class);
        fleetManagement = mock(FleetManagement.class);
        deliveryManagement = mock(DeliveryManagement.class);
        scenarioService = new ScenarioService(scenarioRepository, fleetManagement, deliveryManagement);
    }

    @Test
    void mapsScenarioReferencesThroughPublicPlanningApis() {
        ScenarioDTO input = new ScenarioDTO();
        input.setName("Morning routes");
        input.setVehicleIds(Set.of(10L));
        input.setDeliveryIds(Set.of(20L));

        when(fleetManagement.getVehiclePlanningData(Set.of(10L)))
                .thenReturn(List.of(new VehiclePlanningData(10L, 500.0, true, 1L, 4, 8)));
        when(deliveryManagement.getDeliveryPlanningData(Set.of(20L)))
                .thenReturn(List.of(new DeliveryPlanningData(20L, 100.0, 30L)));

        Scenario scenario = scenarioService.fromDto(input);

        assertEquals(Set.of(10L), scenario.getVehicleIds());
        assertEquals(Set.of(20L), scenario.getDeliveryIds());
        assertEquals(Set.of(10L), scenarioService.toDto(scenario).getVehicleIds());
        assertEquals(Set.of(20L), scenarioService.toDto(scenario).getDeliveryIds());
    }

    @Test
    void rejectsVehicleReferencesMissingFromFleetApi() {
        ScenarioDTO input = new ScenarioDTO();
        input.setName("Morning routes");
        input.setVehicleIds(Set.of(99L));

        when(fleetManagement.getVehiclePlanningData(Set.of(99L))).thenReturn(List.of());

        assertThrows(ResourceNotFoundException.class, () -> scenarioService.fromDto(input));
        verify(deliveryManagement, never()).getDeliveryPlanningData(Set.of());
    }

    @Test
    void rejectsDeliveryReferencesMissingFromDeliveryApi() {
        ScenarioDTO input = new ScenarioDTO();
        input.setName("Morning routes");
        input.setDeliveryIds(Set.of(77L));

        when(fleetManagement.getVehiclePlanningData(Set.of())).thenReturn(List.of());
        when(deliveryManagement.getDeliveryPlanningData(Set.of(77L))).thenReturn(List.of());

        assertThrows(ResourceNotFoundException.class, () -> scenarioService.fromDto(input));
        verify(deliveryManagement).getDeliveryPlanningData(Set.of(77L));
    }
}
