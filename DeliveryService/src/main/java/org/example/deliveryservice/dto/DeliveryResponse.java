package org.example.deliveryservice.dto;

import java.time.LocalDateTime;

public record DeliveryResponse(
        Long id,
        double quantity,
        String notes,
        LocalDateTime timestamp,
        Long customerId
) {
}
