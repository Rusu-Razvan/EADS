package org.example.vehicle_routing_optimization_system.bootstrap;

import org.example.vehicle_routing_optimization_system.customers.api.CustomerProfile;
import org.example.vehicle_routing_optimization_system.customers.internal.application.CustomerService;
import org.example.vehicle_routing_optimization_system.deliveries.internal.domain.model.Delivery;
import org.example.vehicle_routing_optimization_system.deliveries.internal.application.DeliveryService;
import org.example.vehicle_routing_optimization_system.fleet.internal.domain.model.Coordinates;
import org.example.vehicle_routing_optimization_system.fleet.internal.domain.model.Depot;
import org.example.vehicle_routing_optimization_system.fleet.internal.domain.model.Vehicle;
import org.example.vehicle_routing_optimization_system.fleet.internal.application.DepotService;
import org.example.vehicle_routing_optimization_system.fleet.internal.application.VehicleService;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.domain.model.Scenario;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.application.ScenarioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Component
public class VrosRunner implements CommandLineRunner {

    private final CustomerService customerService;
    private final DepotService depotService;
    private final VehicleService vehicleService;
    private final DeliveryService deliveryService;
    private final ScenarioService scenarioService;

    public VrosRunner(CustomerService customerService,
                      DepotService depotService,
                      VehicleService vehicleService,
                      DeliveryService deliveryService,
                      ScenarioService scenarioService) {
        this.customerService = customerService;
        this.depotService = depotService;
        this.vehicleService = vehicleService;
        this.deliveryService = deliveryService;
        this.scenarioService = scenarioService;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println(">>> Pornire VROS Test Runner (Homework Nou) <<<");

        if (!customerService.hasCustomers()) {
            CustomerProfile c1 = customerService.createProfile(
                    "Alexandru Popescu", "alex.popescu@gmail.com", "0721112233",
                    "Str. Principală 15", 10, 20);
            CustomerProfile c2 = customerService.createProfile(
                    "Maria Ionescu", "maria.ionescu@gmail.com", "0733445566",
                    "Bd. Unirii 40", 15, 25);

            // 2. Depozit
            Depot depot = new Depot();
            depot.setName("Depozitul Central București");
            depot.setCoordinates(new Coordinates(0, 0));
            depotService.saveDepot(depot);

            // 3. Vehicule
            Vehicle v1 = new Vehicle();
            v1.setName("Camionetă 1.5T");
            v1.setCapacity(1500.0);
            v1.setDepot(depot);
            vehicleService.saveVehicle(v1);

            Vehicle v2 = new Vehicle();
            v2.setName("Dubă 3.5T");
            v2.setCapacity(3500.0);
            v2.setDepot(depot);
            vehicleService.saveVehicle(v2);

            // 4. Livrări
            Delivery d1 = new Delivery();
            d1.setCustomerId(c1.id());
            d1.setQuantity(250.0);
            d1.setNotes("Livrare fragilă");
            d1.setTimestamp(LocalDateTime.now().plusHours(2));
            deliveryService.saveDelivery(d1);

            Delivery d2 = new Delivery();
            d2.setCustomerId(c2.id());
            d2.setQuantity(500.0);
            d2.setNotes("Livrare paletizată");
            d2.setTimestamp(LocalDateTime.now().plusHours(4));
            deliveryService.saveDelivery(d2);

            // 5. Scenariu (Relația ManyToMany cu Vehicule și Livrări)
            Scenario scenario = new Scenario();
            scenario.setName("Scenariul 1 - București Nord");
            scenario.setVehicleIds(new HashSet<>(Set.of(v1.getId(), v2.getId())));
            scenario.setDeliveryIds(new HashSet<>(Set.of(d1.getId(), d2.getId())));
            scenarioService.saveScenario(scenario);

            System.out.println(">>> Datele de test cu noul model au fost inserate cu succes! <<<");
        } else {
            System.out.println(">>> Baza de date conține deja date. Număr scenarii: " + scenarioService.getAllScenarios().size() + " <<<");
        }
    }
}