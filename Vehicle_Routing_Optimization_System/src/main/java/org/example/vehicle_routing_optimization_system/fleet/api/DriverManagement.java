package org.example.vehicle_routing_optimization_system.fleet.api;

public interface DriverManagement {
    DriverProfile createProfile(String name, String email, String phone);
}
