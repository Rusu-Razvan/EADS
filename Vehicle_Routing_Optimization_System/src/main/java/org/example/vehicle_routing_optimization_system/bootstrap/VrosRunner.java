package org.example.vehicle_routing_optimization_system.bootstrap;

import org.example.vehicle_routing_optimization_system.customers.api.CustomerManagement;
import org.example.vehicle_routing_optimization_system.customers.api.CustomerProfile;
import org.example.vehicle_routing_optimization_system.deliveries.api.CreateDeliveryCommand;
import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryManagement;
import org.example.vehicle_routing_optimization_system.fleet.api.CreateDepotCommand;
import org.example.vehicle_routing_optimization_system.fleet.api.CreateVehicleCommand;
import org.example.vehicle_routing_optimization_system.fleet.api.FleetManagement;
import org.example.vehicle_routing_optimization_system.routeplanning.api.CreateScenarioCommand;
import org.example.vehicle_routing_optimization_system.routeplanning.api.ScenarioManagement;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Set;

@Component
public class VrosRunner implements CommandLineRunner {

    private final CustomerManagement customerManagement;
    private final FleetManagement fleetManagement;
    private final DeliveryManagement deliveryManagement;
    private final ScenarioManagement scenarioManagement;

    public VrosRunner(CustomerManagement customerManagement,
                      FleetManagement fleetManagement,
                      DeliveryManagement deliveryManagement,
                      ScenarioManagement scenarioManagement) {
        this.customerManagement = customerManagement;
        this.fleetManagement = fleetManagement;
        this.deliveryManagement = deliveryManagement;
        this.scenarioManagement = scenarioManagement;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println(">>> Pornire VROS Test Runner (Homework Nou) <<<");

        if (!customerManagement.hasCustomers()) {
            CustomerProfile c1 = customerManagement.createProfile(
                    "Alexandru Popescu", "alex.popescu@gmail.com", "0721112233",
                    "Str. Principală 15", 10, 20);
            CustomerProfile c2 = customerManagement.createProfile(
                    "Maria Ionescu", "maria.ionescu@gmail.com", "0733445566",
                    "Bd. Unirii 40", 15, 25);

            Long depotId = fleetManagement.createDepot(
                    new CreateDepotCommand("Depozitul Central București", 0, 0));
            Long firstVehicleId = fleetManagement.createVehicle(
                    new CreateVehicleCommand("Camionetă 1.5T", 1500.0, depotId));
            Long secondVehicleId = fleetManagement.createVehicle(
                    new CreateVehicleCommand("Dubă 3.5T", 3500.0, depotId));

            Long firstDeliveryId = deliveryManagement.createDelivery(new CreateDeliveryCommand(
                    c1.id(), 250.0, "Livrare fragilă", LocalDateTime.now().plusHours(2)));
            Long secondDeliveryId = deliveryManagement.createDelivery(new CreateDeliveryCommand(
                    c2.id(), 500.0, "Livrare paletizată", LocalDateTime.now().plusHours(4)));

            scenarioManagement.createScenario(new CreateScenarioCommand(
                    "Scenariul 1 - București Nord",
                    Set.of(firstVehicleId, secondVehicleId),
                    Set.of(firstDeliveryId, secondDeliveryId)));

            System.out.println(">>> Datele de test cu noul model au fost inserate cu succes! <<<");
        } else {
            System.out.println(">>> Baza de date conține deja date. Număr scenarii: " + scenarioManagement.countScenarios() + " <<<");
        }
    }
}