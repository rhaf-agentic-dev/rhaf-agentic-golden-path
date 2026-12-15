package org.rhaf.agentic.orders.application;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateOrderCommand(
        @NotBlank String customerId,
        @NotBlank String sku,
        @Min(1) int quantity) {
}

