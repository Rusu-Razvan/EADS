package org.example.vehicle_routing_optimization_system.fleet.internal.application;

import org.example.vehicle_routing_optimization_system.fleet.api.FleetManagement;
import org.example.vehicle_routing_optimization_system.fleet.api.VehiclePlanningData;
import org.example.vehicle_routing_optimization_system.fleet.internal.domain.model.Vehicle;
import org.example.vehicle_routing_optimization_system.fleet.internal.domain.model.Depot;
import org.example.vehicle_routing_optimization_system.fleet.internal.infrastructure.persistence.DepotRepository;
import org.example.vehicle_routing_optimization_system.exception.ResourceNotFoundException;
import org.example.vehicle_routing_optimization_system.fleet.internal.infrastructure.persistence.VehicleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Service
public class VehicleService implements FleetManagement {

    private static final Logger logger = LoggerFactory.getLogger(VehicleService.class);

    private final VehicleRepository vehicleRepository;
    private final DepotRepository depotRepository;

    public VehicleService(VehicleRepository vehicleRepository, DepotRepository depotRepository) {
        this.vehicleRepository = vehicleRepository;
        this.depotRepository = depotRepository;
    }

    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    public Optional<Vehicle> getVehicleById(Long id) {
        return vehicleRepository.findById(id);
    }

    public Vehicle saveVehicle(Vehicle vehicle) {
        Vehicle saved = vehicleRepository.save(vehicle);
        logger.info("Saved vehicle {}", saved.getId());
        return saved;
    }

    public void deleteVehicle(Long id) {
        if (!vehicleRepository.existsById(id)) throw new ResourceNotFoundException("Vehiculul nu a fost găsit.");
        vehicleRepository.deleteById(id);
        logger.info("Deleted vehicle {}", id);
    }

    public Vehicle getRequired(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehiculul cu ID-ul " + id + " nu a fost găsit."));
    }

    public Depot getDepot(Long id) {
        return depotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Depozitul cu ID-ul " + id + " nu a fost găsit."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiclePlanningData> getVehiclePlanningData(Collection<Long> vehicleIds) {
        return vehicleRepository.findAllById(vehicleIds).stream()
                .map(vehicle -> {
                    Depot depot = vehicle.getDepot();
                    return new VehiclePlanningData(
                            vehicle.getId(),
                            vehicle.getCapacity(),
                            vehicle.isAvailable(),
                            depot.getId(),
                            depot.getCoordinates().getX(),
                            depot.getCoordinates().getY());
                })
                .toList();
    }
}