package org.example.deliveryservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record DeliveryRequest(
        @NotNull Long customerId,
        @Positive double quantity,
        String notes,
        @NotNull LocalDateTime timestamp
) {
}
