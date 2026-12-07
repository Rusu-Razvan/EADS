package org.example.vehicle_routing_optimization_system.deliveries.internal.web;

import org.example.vehicle_routing_optimization_system.customers.api.CustomerManagement;
import org.example.vehicle_routing_optimization_system.deliveries.api.CreateDeliveryCommand;
import org.example.vehicle_routing_optimization_system.deliveries.internal.RemoteServiceUnavailableException;
import org.example.vehicle_routing_optimization_system.deliveries.internal.application.DeliveryCreationService;
import org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.client.DeliveryServiceClient;
import org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.security.DeliveryAuthorization;
import org.example.vehicle_routing_optimization_system.identity.internal.infrastructure.security.JwtAuthenticationFilter;
import org.example.vehicle_routing_optimization_system.deliveries.internal.web.dto.DeliveryDTO;
import org.example.vehicle_routing_optimization_system.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = DeliveryController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtAuthenticationFilter.class))
@ActiveProfiles("test")
@Import({
        DeliveryAuthorization.class,
        GlobalExceptionHandler.class,
        DeliveryControllerTests.TestConfig.class
})
class DeliveryControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DeliveryServiceClient deliveryServiceClient;

    @Autowired
    private DeliveryCreationService deliveryCreationService;

    @Autowired
    private CustomerManagement customerManagement;

    @BeforeEach
    void resetMocks() {
        reset(deliveryServiceClient, deliveryCreationService, customerManagement);
    }

    @Test
    void customerListIsFilteredByCustomerAssociatedWithIdentity() throws Exception {
        when(customerManagement.findCustomerIdByPersonId(7L)).thenReturn(Optional.of(42L));
        when(deliveryServiceClient.getDeliveriesByCustomerId(42L))
                .thenReturn(List.of(delivery(17L, 42L)));

        mockMvc.perform(get("/api/deliveries?customerId=99").session(session("CUSTOMER", 7L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(17));

        verify(deliveryServiceClient).getDeliveriesByCustomerId(42L);
        verifyNoInteractionsOnAllDeliveries();
    }

    @Test
    void adminCanListAllDeliveries() throws Exception {
        when(deliveryServiceClient.getAllDeliveries()).thenReturn(List.of(delivery(17L, 42L)));

        mockMvc.perform(get("/api/deliveries").session(session("ADMIN", 1L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(17));

        verify(deliveryServiceClient).getAllDeliveries();
    }

    @Test
    void customerCanReadOwnedDeliveryOnly() throws Exception {
        when(deliveryServiceClient.getDeliveryById(17L)).thenReturn(delivery(42L, 42L));
        when(customerManagement.isOwnedByPerson(42L, 7L)).thenReturn(true);

        mockMvc.perform(get("/api/deliveries/17").session(session("CUSTOMER", 7L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(42));

        verify(deliveryServiceClient, org.mockito.Mockito.times(2)).getDeliveryById(17L);
    }

    @Test
    void customerCannotReadAnotherCustomersDelivery() throws Exception {
        when(deliveryServiceClient.getDeliveryById(17L)).thenReturn(delivery(43L, 43L));
        when(customerManagement.isOwnedByPerson(43L, 7L)).thenReturn(false);

        mockMvc.perform(get("/api/deliveries/17").session(session("CUSTOMER", 7L)))
                .andExpect(status().isForbidden());

        verify(deliveryServiceClient).getDeliveryById(17L);
    }

    @Test
    void customerCanCreateForTheirOwnCustomerProfile() throws Exception {
        when(customerManagement.isOwnedByPerson(42L, 7L)).thenReturn(true);
        when(customerManagement.existsById(42L)).thenReturn(true);
        when(deliveryCreationService.createDelivery(command(42L))).thenReturn(delivery(17L, 42L));

        mockMvc.perform(post("/api/deliveries")
                        .session(session("CUSTOMER", 7L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody(42L)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(17));

        verify(deliveryCreationService).createDelivery(command(42L));
    }

    @Test
    void customerCannotCreateForAnotherCustomerProfile() throws Exception {
        when(customerManagement.isOwnedByPerson(43L, 7L)).thenReturn(false);

        mockMvc.perform(post("/api/deliveries")
                        .session(session("CUSTOMER", 7L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody(43L)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(deliveryServiceClient, deliveryCreationService);
    }

    @Test
    void putKeepsExistingCustomerIdUpdateSemantics() throws Exception {
        when(deliveryServiceClient.getDeliveryById(17L)).thenReturn(delivery(17L, 42L));
        when(customerManagement.existsById(43L)).thenReturn(true);
        when(deliveryServiceClient.updateDelivery(17L, command(43L)))
                .thenReturn(delivery(17L, 43L));

        mockMvc.perform(put("/api/deliveries/17")
                        .session(session("ADMIN", 1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody(43L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(43));

        verify(deliveryServiceClient).updateDelivery(17L, command(43L));
    }

    @Test
    void customerCanUpdateOwnedDeliveryAndKeepExistingCustomerIdChangeBehavior() throws Exception {
        when(deliveryServiceClient.getDeliveryById(17L)).thenReturn(delivery(17L, 42L));
        when(customerManagement.isOwnedByPerson(42L, 7L)).thenReturn(true);
        when(customerManagement.existsById(43L)).thenReturn(true);
        when(deliveryServiceClient.updateDelivery(17L, command(43L)))
                .thenReturn(delivery(17L, 43L));

        mockMvc.perform(put("/api/deliveries/17")
                        .session(session("CUSTOMER", 7L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody(43L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(43));

        verify(deliveryServiceClient, org.mockito.Mockito.times(2)).getDeliveryById(17L);
        verify(deliveryServiceClient).updateDelivery(17L, command(43L));
    }

    @Test
    void customerCannotUpdateAnotherCustomersDelivery() throws Exception {
        when(deliveryServiceClient.getDeliveryById(17L)).thenReturn(delivery(17L, 42L));
        when(customerManagement.isOwnedByPerson(42L, 7L)).thenReturn(false);

        mockMvc.perform(put("/api/deliveries/17")
                        .session(session("CUSTOMER", 7L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody(43L)))
                .andExpect(status().isForbidden());

        verify(deliveryServiceClient).getDeliveryById(17L);
        org.mockito.Mockito.verify(deliveryServiceClient, org.mockito.Mockito.never())
                .updateDelivery(org.mockito.ArgumentMatchers.eq(17L), org.mockito.ArgumentMatchers.any());
    }
    @Test
    void deleteIsReservedForAdmin() throws Exception {
        mockMvc.perform(delete("/api/deliveries/17").session(session("CUSTOMER", 7L)))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/deliveries/17").session(session("ADMIN", 1L)))
                .andExpect(status().isNoContent());

        verify(deliveryServiceClient).deleteDelivery(17L);
    }

    @Test
    void remoteNotFoundRemainsNotFoundAndConnectivityFailureIsNotMappedToNotFound() throws Exception {
        when(deliveryServiceClient.getDeliveryById(404L)).thenThrow(notFoundException());
        when(deliveryServiceClient.getDeliveryById(503L))
                .thenThrow(new RemoteServiceUnavailableException(
                        "DeliveryService is unavailable after retries.",
                        new ResourceAccessException("DeliveryService unavailable")));
        when(deliveryServiceClient.getDeliveryById(504L))
                .thenThrow(new ResourceAccessException("DeliveryService unavailable"));

        mockMvc.perform(get("/api/deliveries/404").session(session("ADMIN", 1L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Livrarea cu ID-ul 404 nu a fost găsită."));

        mockMvc.perform(get("/api/deliveries/503").session(session("ADMIN", 1L)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.error").value("Serviciul remote solicitat nu este disponibil."))
                .andExpect(header().string(HttpHeaders.RETRY_AFTER, "5"));

        mockMvc.perform(get("/api/deliveries/504").session(session("ADMIN", 1L)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(header().string(HttpHeaders.RETRY_AFTER, "5"));
    }

    @Test
    void failedRemoteCreateReturnsServiceUnavailable() throws Exception {
        when(customerManagement.existsById(42L)).thenReturn(true);
        when(deliveryCreationService.createDelivery(command(42L)))
                .thenThrow(serverErrorException());

        mockMvc.perform(post("/api/deliveries")
                        .session(session("ADMIN", 1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody(42L)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(header().string(HttpHeaders.RETRY_AFTER, "5"));

        verify(deliveryCreationService).createDelivery(command(42L));
    }

    private void verifyNoInteractionsOnAllDeliveries() {
        org.mockito.Mockito.verify(deliveryServiceClient, org.mockito.Mockito.never()).getAllDeliveries();
    }

    private static MockHttpSession session(String role, Long personId) {
        var authentication = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                "test-user",
                "n/a",
                List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + role)));
        authentication.setDetails(personId);
        var securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authentication);
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, securityContext);
        return session;
    }

    private static DeliveryDTO delivery(Long id, Long customerId) {
        DeliveryDTO delivery = new DeliveryDTO();
        delivery.setId(id);
        delivery.setCustomerId(customerId);
        delivery.setQuantity(3.5);
        delivery.setNotes("Test");
        delivery.setTimestamp(LocalDateTime.of(2026, 12, 5, 10, 30));
        return delivery;
    }

    private static CreateDeliveryCommand command(Long customerId) {
        return new CreateDeliveryCommand(
                customerId,
                3.5,
                "Test",
                LocalDateTime.of(2026, 12, 5, 10, 30));
    }

    private static String requestBody(Long customerId) {
        return """
                {
                  "customerId": %d,
                  "quantity": 3.5,
                  "notes": "Test",
                  "timestamp": "2026-12-05T10:30:00"
                }
                """.formatted(customerId);
    }

    private static HttpClientErrorException.NotFound notFoundException() {
        return (HttpClientErrorException.NotFound) HttpClientErrorException.create(
                HttpStatus.NOT_FOUND,
                "Not Found",
                HttpHeaders.EMPTY,
                new byte[0],
                StandardCharsets.UTF_8);
    }

    private static HttpServerErrorException serverErrorException() {
        return HttpServerErrorException.create(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Service Unavailable",
                HttpHeaders.EMPTY,
                new byte[0],
                StandardCharsets.UTF_8);
    }

    @TestConfiguration(proxyBeanMethods = false)
    @EnableWebSecurity
    @EnableMethodSecurity
    static class TestConfig {

        @Bean
        DeliveryServiceClient deliveryServiceClient() {
            return mock(DeliveryServiceClient.class);
        }

        @Bean
        DeliveryCreationService deliveryCreationService() {
            return mock(DeliveryCreationService.class);
        }

        @Bean
        CustomerManagement customerManagement() {
            return mock(CustomerManagement.class);
        }

        @Bean
        org.springframework.security.web.SecurityFilterChain deliveryTestSecurityFilterChain(
                HttpSecurity http
        ) throws Exception {
            return http
                    .csrf(csrf -> csrf.disable())
                    .authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll())
                    .build();
        }
    }
}
