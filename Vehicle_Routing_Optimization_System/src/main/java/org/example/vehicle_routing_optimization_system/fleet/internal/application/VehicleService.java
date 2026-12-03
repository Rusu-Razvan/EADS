package org.example.vehicle_routing_optimization_system.fleet.internal.application;

import org.example.vehicle_routing_optimization_system.fleet.api.FleetManagement;
import org.example.vehicle_routing_optimization_system.fleet.api.CreateDepotCommand;
import org.example.vehicle_routing_optimization_system.fleet.api.CreateVehicleCommand;
import org.example.vehicle_routing_optimization_system.fleet.api.VehiclePlanningData;
import org.example.vehicle_routing_optimization_system.fleet.internal.domain.model.Vehicle;
import org.example.vehicle_routing_optimization_system.fleet.internal.domain.model.Depot;
import org.example.vehicle_routing_optimization_system.fleet.internal.domain.model.Coordinates;
import org.example.vehicle_routing_optimization_system.fleet.internal.infrastructure.persistence.DepotRepository;
import org.example.vehicle_routing_optimization_system.exception.ResourceNotFoundException;
import org.example.vehicle_routing_optimization_system.fleet.internal.infrastructure.persistence.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Service
public class VehicleService implements FleetManagement {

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
        return vehicleRepository.save(vehicle);
    }

    public void deleteVehicle(Long id) {
        if (!vehicleRepository.existsById(id)) throw new ResourceNotFoundException("Vehiculul nu a fost găsit.");
        vehicleRepository.deleteById(id);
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
    @Transactional
    public Long createDepot(CreateDepotCommand command) {
        Depot depot = new Depot(command.name(), new Coordinates(command.x(), command.y()));
        return depotRepository.save(depot).getId();
    }

    @Override
    @Transactional
    public Long createVehicle(CreateVehicleCommand command) {
        Depot depot = getDepot(command.depotId());
        Vehicle vehicle = new Vehicle(command.name(), command.capacity(), depot);
        return vehicleRepository.save(vehicle).getId();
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