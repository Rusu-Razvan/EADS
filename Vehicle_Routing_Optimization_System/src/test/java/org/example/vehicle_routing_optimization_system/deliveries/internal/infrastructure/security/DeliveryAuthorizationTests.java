package org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.security;

import org.example.vehicle_routing_optimization_system.customers.api.CustomerManagement;
import org.example.vehicle_routing_optimization_system.deliveries.internal.RemoteServiceUnavailableException;
import org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.client.DeliveryServiceClient;
import org.example.vehicle_routing_optimization_system.deliveries.internal.web.dto.DeliveryDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DeliveryAuthorizationTests {

    private DeliveryServiceClient deliveryServiceClient;
    private CustomerManagement customerManagement;
    private DeliveryAuthorization authorization;

    @BeforeEach
    void setUp() {
        deliveryServiceClient = mock(DeliveryServiceClient.class);
        customerManagement = mock(CustomerManagement.class);
        authorization = new DeliveryAuthorization(deliveryServiceClient, customerManagement);
    }

    @Test
    void checksRemoteDeliveryOwnerThroughCustomerManagement() {
        DeliveryDTO delivery = delivery(42L);
        when(deliveryServiceClient.getDeliveryById(17L)).thenReturn(delivery);
        when(customerManagement.isOwnedByPerson(42L, 7L)).thenReturn(true);

        assertTrue(authorization.isOwner(17L, customerAuthentication(7L)));

        verify(deliveryServiceClient).getDeliveryById(17L);
        verify(customerManagement).isOwnedByPerson(42L, 7L);
    }

    @Test
    void deniesCustomerWhoDoesNotOwnRemoteDelivery() {
        when(deliveryServiceClient.getDeliveryById(17L)).thenReturn(delivery(42L));
        when(customerManagement.isOwnedByPerson(42L, 7L)).thenReturn(false);

        assertFalse(authorization.isOwner(17L, customerAuthentication(7L)));
    }

    @Test
    void treatsMissingDeliveryAsNotOwned() {
        when(deliveryServiceClient.getDeliveryById(17L))
                .thenThrow(notFoundException());

        assertFalse(authorization.isOwner(17L, customerAuthentication(7L)));
    }

    @Test
    void doesNotTreatServiceUnavailabilityAsAuthorizationDenial() {
        when(deliveryServiceClient.getDeliveryById(17L))
                .thenThrow(new RemoteServiceUnavailableException(
                        "DeliveryService is unavailable after retries.",
                        new ResourceAccessException("DeliveryService unavailable")));

        assertThrows(RemoteServiceUnavailableException.class,
                () -> authorization.isOwner(17L, customerAuthentication(7L)));
    }

    @Test
    void requiresIdentityOwnedCustomerForCreationAuthorization() {
        when(customerManagement.isOwnedByPerson(42L, 7L)).thenReturn(true);

        assertTrue(authorization.isCustomerOwner(42L, customerAuthentication(7L)));
        assertFalse(authorization.isCustomerOwner(43L, customerAuthentication(7L)));
        verifyNoInteractions(deliveryServiceClient);
    }

    private static DeliveryDTO delivery(Long customerId) {
        DeliveryDTO delivery = new DeliveryDTO();
        delivery.setId(17L);
        delivery.setCustomerId(customerId);
        return delivery;
    }

    private static Authentication customerAuthentication(Long personId) {
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "customer",
                        "n/a",
                        List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
        authentication.setDetails(personId);
        return authentication;
    }

    private static HttpClientErrorException.NotFound notFoundException() {
        return (HttpClientErrorException.NotFound) HttpClientErrorException.create(
                HttpStatus.NOT_FOUND,
                "Not Found",
                HttpHeaders.EMPTY,
                new byte[0],
                StandardCharsets.UTF_8);
    }
}
