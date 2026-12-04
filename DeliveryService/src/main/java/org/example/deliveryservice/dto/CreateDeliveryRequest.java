package org.example.deliveryservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record CreateDeliveryRequest(
        @NotNull Long customerId,
        @Positive double quantity,
        String notes,
        @NotNull LocalDateTime timestamp
) {
}
