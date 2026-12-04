package org.example.vehicle_routing_optimization_system;

import org.example.vehicle_routing_optimization_system.customers.api.CustomerManagement;
import org.example.vehicle_routing_optimization_system.customers.internal.application.CustomerService;
import org.example.vehicle_routing_optimization_system.customers.internal.infrastructure.security.CustomerAuthorization;
import org.example.vehicle_routing_optimization_system.customers.internal.web.dto.CustomerDTO;
import org.example.vehicle_routing_optimization_system.fleet.internal.infrastructure.persistence.DriverRepository;
import org.example.vehicle_routing_optimization_system.identity.internal.application.AuthService;
import org.example.vehicle_routing_optimization_system.identity.internal.domain.model.User;
import org.example.vehicle_routing_optimization_system.identity.internal.infrastructure.persistence.UserRepository;
import org.example.vehicle_routing_optimization_system.identity.internal.infrastructure.security.JwtAuthenticationFilter;
import org.example.vehicle_routing_optimization_system.identity.internal.infrastructure.security.JwtUtils;
import org.example.vehicle_routing_optimization_system.persons.api.PersonManagement;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.sql.init.mode=always",
        "spring.datasource.url=jdbc:h2:mem:vros-seed-test;DB_CLOSE_DELAY=-1"
})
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

    @Autowired
    private CustomerAuthorization customerAuthorization;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private JwtUtils jwtUtils;

    @Test
    void contextLoads() {
    }

    @Test
    void developmentSeedCreatesSampleCustomers() {
        assertTrue(customerService.getAllCustomersDTO().stream()
                .anyMatch(customer -> customer.getEmail().equals("alex.popescu@gmail.com")));
    }

    @Test
    @Transactional
    void registrationLinksProfilesAndUserToIndependentPersonRecords() throws Exception {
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
        assertEquals("Customer Person", customerService.getAllCustomersDTO().stream()
                .filter(dto -> dto.getId().equals(customerProfileId))
                .findFirst().orElseThrow().getName());

        String jwt = jwtUtils.generateJwtToken(
                new org.springframework.security.core.userdetails.User(
                        customerEmail, "unused", List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))),
                customerUser.getPersonId());
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + jwt);
        SecurityContextHolder.clearContext();
        try {
            jwtAuthenticationFilter.doFilter(request, new MockHttpServletResponse(), (req, res) -> { });
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            assertNotNull(authentication);
            assertEquals(customerUser.getPersonId(), authentication.getDetails());
            assertTrue(customerAuthorization.isOwner(customerProfileId, authentication));
        } finally {
            SecurityContextHolder.clearContext();
        }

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
