package org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.client;

import org.example.vehicle_routing_optimization_system.deliveries.api.CreateDeliveryCommand;
import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryPlanningData;
import org.example.vehicle_routing_optimization_system.deliveries.internal.application.DeliveryCreationService;
import org.example.vehicle_routing_optimization_system.deliveries.internal.web.dto.DeliveryDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeliveryManagementRestAdapterTests {

    private DeliveryServiceClient deliveryServiceClient;
    private DeliveryCreationService deliveryCreationService;
    private DeliveryManagementRestAdapter adapter;

    @BeforeEach
    void setUp() {
        deliveryServiceClient = mock(DeliveryServiceClient.class);
        deliveryCreationService = mock(DeliveryCreationService.class);
        adapter = new DeliveryManagementRestAdapter(deliveryServiceClient, deliveryCreationService);
    }

    @Test
    void delegatesDeliveryCreationAndReturnsRemoteId() {
        CreateDeliveryCommand command = new CreateDeliveryCommand(
                42L,
                3.5,
                "Fragile",
                LocalDateTime.of(2026, 12, 5, 10, 30));
        DeliveryDTO response = new DeliveryDTO();
        response.setId(17L);
        when(deliveryCreationService.createDelivery(command)).thenReturn(response);

        assertEquals(17L, adapter.createDelivery(command));

        verify(deliveryCreationService).createDelivery(command);
    }

    @Test
    void delegatesPlanningDataLookupAndReturnsContractData() {
        Set<Long> deliveryIds = Set.of(17L, 18L);
        List<DeliveryPlanningData> expected = List.of(
                new DeliveryPlanningData(17L, 3.5, 42L),
                new DeliveryPlanningData(18L, 7.0, 43L));
        when(deliveryServiceClient.getPlanningData(deliveryIds)).thenReturn(expected);

        assertEquals(expected, adapter.getDeliveryPlanningData(deliveryIds));

        verify(deliveryServiceClient).getPlanningData(deliveryIds);
    }
}
