package org.example.deliveryservice.controller;

import jakarta.validation.Valid;
import org.example.deliveryservice.dto.DeliveryRequest;
import org.example.deliveryservice.dto.DeliveryPlanningData;
import org.example.deliveryservice.dto.DeliveryResponse;
import org.example.deliveryservice.service.DeliveryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @GetMapping
    public List<DeliveryResponse> getDeliveries(
            @RequestParam(required = false) Long customerId
    ) {
        return deliveryService.getDeliveries(customerId);
    }

    @PostMapping
    public ResponseEntity<DeliveryResponse> createDelivery(
            @Valid @RequestBody DeliveryRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(deliveryService.createDelivery(request));
    }

    @GetMapping("/{id}")
    public DeliveryResponse getDelivery(@PathVariable Long id) {
        return deliveryService.getDelivery(id);
    }

    @PutMapping("/{id}")
    public DeliveryResponse updateDelivery(
            @PathVariable Long id,
            @Valid @RequestBody DeliveryRequest request
    ) {
        return deliveryService.updateDelivery(id, request);
    }

    @GetMapping("/planning-data")
    public List<DeliveryPlanningData> getPlanningData(@RequestParam List<Long> ids) {
        return deliveryService.getPlanningData(ids);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDelivery(@PathVariable Long id) {
        deliveryService.deleteDelivery(id);
    }
}
