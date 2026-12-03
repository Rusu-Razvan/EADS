package org.example.vehicle_routing_optimization_system;

import org.example.vehicle_routing_optimization_system.customers.api.CustomerManagement;
import org.example.vehicle_routing_optimization_system.customers.internal.application.CustomerService;
import org.example.vehicle_routing_optimization_system.customers.internal.web.dto.CustomerDTO;
import org.example.vehicle_routing_optimization_system.fleet.internal.infrastructure.persistence.DriverRepository;
import org.example.vehicle_routing_optimization_system.identity.internal.application.AuthService;
import org.example.vehicle_routing_optimization_system.identity.internal.domain.model.User;
import org.example.vehicle_routing_optimization_system.identity.internal.infrastructure.persistence.UserRepository;
import org.example.vehicle_routing_optimization_system.persons.api.PersonManagement;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("dev")
class VehicleRoutingOptimizationSystemApplicationTests {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerManagement customerManagement;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private PersonManagement personManagement;

    @Test
    void contextLoads() {
    }

    @Test
    @Transactional
    void registrationLinksProfilesAndUserToIndependentPersonRecords() {
        String customerEmail = "customer.person@test.local";
        Map<String, Object> customerResult = authService.register(Map.of(
                "email", customerEmail,
                "password", "test-password",
                "name", "Customer Person",
                "address", "Customer Address",
                "x", "5",
                "y", "8"));
        User customerUser = userRepository.findByEmail(customerEmail).orElseThrow();
        Long customerProfileId = ((Number) customerResult.get("profileId")).longValue();
        assertNotNull(customerUser.getPersonId());
        assertTrue(customerManagement.isOwnedByPerson(customerProfileId, customerUser.getPersonId()));
        CustomerDTO customer = customerService.getCustomerDTOById(customerProfileId);
        assertEquals("Customer Person", customer.getName());
        assertEquals(customerEmail, customer.getEmail());

        String driverEmail = "driver.person@test.local";
        Map<String, Object> driverResult = authService.register(Map.of(
                "email", driverEmail,
                "password", "test-password",
                "name", "Driver Person",
                "role", "ROLE_DRIVER"));
        User driverUser = userRepository.findByEmail(driverEmail).orElseThrow();
        Long driverProfileId = ((Number) driverResult.get("profileId")).longValue();
        assertNotNull(driverUser.getPersonId());
        assertEquals(driverUser.getPersonId(),
                driverRepository.findById(driverProfileId).orElseThrow().getPersonId());
        assertEquals("Driver Person", personManagement.getPerson(driverUser.getPersonId()).name());
    }
}
