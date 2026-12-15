package org.rhaf.agentic.orders.rest;

import org.rhaf.agentic.orders.application.CreateOrderCommand;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateOrderRequest(
        @NotBlank String customerId,
        @NotBlank String sku,
        @Min(1) int quantity) {

    CreateOrderCommand toCommand() {
        return new CreateOrderCommand(customerId, sku, quantity);
    }
}

