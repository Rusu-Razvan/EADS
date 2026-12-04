package org.example.vehicle_routing_optimization_system.deliveries.internal.web;

import jakarta.validation.Valid;
import org.example.vehicle_routing_optimization_system.customers.api.CustomerManagement;
import org.example.vehicle_routing_optimization_system.deliveries.api.CreateDeliveryCommand;
import org.example.vehicle_routing_optimization_system.deliveries.internal.application.DeliveryCreationService;
import org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.client.DeliveryServiceClient;
import org.example.vehicle_routing_optimization_system.deliveries.internal.web.dto.DeliveryDTO;
import org.example.vehicle_routing_optimization_system.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final DeliveryServiceClient deliveryServiceClient;
    private final DeliveryCreationService deliveryCreationService;
    private final CustomerManagement customerManagement;

    public DeliveryController(
            DeliveryServiceClient deliveryServiceClient,
            DeliveryCreationService deliveryCreationService,
            CustomerManagement customerManagement
    ) {
        this.deliveryServiceClient = deliveryServiceClient;
        this.deliveryCreationService = deliveryCreationService;
        this.customerManagement = customerManagement;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public List<DeliveryDTO> all(Authentication authentication) {
        if (isAdmin(authentication)) {
            return deliveryServiceClient.getAllDeliveries();
        }

        Long personId = getPersonId(authentication);
        if (personId == null) {
            return List.of();
        }
        return customerManagement.findCustomerIdByPersonId(personId)
                .map(deliveryServiceClient::getDeliveriesByCustomerId)
                .orElseGet(List::of);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @deliveryAuthorization.isOwner(#id, authentication)")
    public DeliveryDTO one(@PathVariable Long id) {
        return withNotFoundAsResourceNotFound(id,
                () -> requireDeliveryResponse(deliveryServiceClient.getDeliveryById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or @deliveryAuthorization.isCustomerOwner(#input.customerId, authentication)")
    public ResponseEntity<DeliveryDTO> create(@Valid @RequestBody DeliveryDTO input) {
        requireExistingCustomer(input.getCustomerId());
        DeliveryDTO created = requireDeliveryResponse(
                deliveryCreationService.createDelivery(toCommand(input)));
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @deliveryAuthorization.isOwner(#id, authentication)")
    public DeliveryDTO update(@PathVariable Long id, @Valid @RequestBody DeliveryDTO input) {
        withNotFoundAsResourceNotFound(id,
                () -> requireDeliveryResponse(deliveryServiceClient.getDeliveryById(id)));
        requireExistingCustomer(input.getCustomerId());
        return withNotFoundAsResourceNotFound(id,
                () -> requireDeliveryResponse(deliveryServiceClient.updateDelivery(id, toCommand(input))));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        withNotFoundAsResourceNotFound(id, () -> {
            deliveryServiceClient.deleteDelivery(id);
            return null;
        });
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }

    private Long getPersonId(Authentication authentication) {
        return authentication != null && authentication.getDetails() instanceof Long personId
                ? personId
                : null;
    }

    private CreateDeliveryCommand toCommand(DeliveryDTO input) {
        return new CreateDeliveryCommand(
                input.getCustomerId(),
                input.getQuantity(),
                input.getNotes(),
                input.getTimestamp());
    }

    private void requireExistingCustomer(Long customerId) {
        if (customerId == null || !customerManagement.existsById(customerId)) {
            throw new ResourceNotFoundException("Clientul nu a fost găsit.");
        }
    }

    private DeliveryDTO requireDeliveryResponse(DeliveryDTO response) {
        return Objects.requireNonNull(response, "DeliveryService returned an empty delivery response.");
    }

    private <T> T withNotFoundAsResourceNotFound(Long id, Supplier<T> operation) {
        try {
            return operation.get();
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResourceNotFoundException("Livrarea cu ID-ul " + id + " nu a fost găsită.");
        }
    }
}
