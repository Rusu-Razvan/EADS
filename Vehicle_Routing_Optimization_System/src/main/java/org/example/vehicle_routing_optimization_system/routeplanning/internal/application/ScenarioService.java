package org.example.vehicle_routing_optimization_system.routeplanning.internal.application;

import org.example.vehicle_routing_optimization_system.exception.ResourceNotFoundException;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.domain.model.Scenario;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.web.dto.ScenarioDTO;
import org.example.vehicle_routing_optimization_system.fleet.api.FleetManagement;
import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryManagement;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.infrastructure.persistence.ScenarioRepository;
import org.example.vehicle_routing_optimization_system.routeplanning.api.CreateScenarioCommand;
import org.example.vehicle_routing_optimization_system.routeplanning.api.ScenarioManagement;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ScenarioService implements ScenarioManagement {

    private final ScenarioRepository scenarioRepository;
    private final FleetManagement fleetManagement;
    private final DeliveryManagement deliveryManagement;

    public ScenarioService(ScenarioRepository scenarioRepository, FleetManagement fleetManagement,
                           DeliveryManagement deliveryManagement) {
        this.scenarioRepository = scenarioRepository;
        this.fleetManagement = fleetManagement;
        this.deliveryManagement = deliveryManagement;
    }

    public List<Scenario> getAllScenarios() {
        return scenarioRepository.findAll();
    }

    public Scenario getScenarioById(Long id) {
        return scenarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Scenariul cu ID-ul " + id + " nu a fost găsit."));
    }

    public void saveScenario(Scenario scenario) {
        scenarioRepository.save(scenario);
    }

    @Override
    public Long createScenario(CreateScenarioCommand command) {
        ScenarioDTO dto = new ScenarioDTO();
        dto.setName(command.name());
        dto.setVehicleIds(command.vehicleIds());
        dto.setDeliveryIds(command.deliveryIds());
        Scenario scenario = fromDto(dto);
        return scenarioRepository.save(scenario).getId();
    }

    @Override
    public long countScenarios() {
        return scenarioRepository.count();
    }

    public ScenarioDTO toDto(Scenario scenario) {
        ScenarioDTO dto = new ScenarioDTO();
        dto.setId(scenario.getId());
        dto.setName(scenario.getName());
        dto.setVehicleIds(new HashSet<>(scenario.getVehicleIds()));
        dto.setDeliveryIds(new HashSet<>(scenario.getDeliveryIds()));
        return dto;
    }

    public Scenario fromDto(ScenarioDTO dto) {
        Set<Long> vehicleIds = dto.getVehicleIds() == null
                ? new HashSet<>() : new HashSet<>(dto.getVehicleIds());
        Set<Long> deliveryIds = dto.getDeliveryIds() == null
                ? new HashSet<>() : new HashSet<>(dto.getDeliveryIds());

        if (fleetManagement.getVehiclePlanningData(vehicleIds).size() != vehicleIds.size()) {
            throw new ResourceNotFoundException("Unul dintre vehiculele scenariului nu există.");
        }
        if (deliveryManagement.getDeliveryPlanningData(deliveryIds).size() != deliveryIds.size()) {
            throw new ResourceNotFoundException("Una dintre livrările scenariului nu există.");
        }

        Scenario scenario = new Scenario();
        scenario.setName(dto.getName());
        scenario.setVehicleIds(vehicleIds);
        scenario.setDeliveryIds(deliveryIds);
        return scenario;
    }

    public void deleteScenario(Long id) {
        if (!scenarioRepository.existsById(id)) {
            throw new ResourceNotFoundException("Scenariul cu ID-ul " + id + " nu a fost găsit pentru ștergere.");
        }
        scenarioRepository.deleteById(id);
    }
}