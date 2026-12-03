package org.example.vehicle_routing_optimization_system.fleet.api;

import java.util.Collection;
import java.util.List;

public interface FleetManagement {
    List<VehiclePlanningData> getVehiclePlanningData(Collection<Long> vehicleIds);
}
