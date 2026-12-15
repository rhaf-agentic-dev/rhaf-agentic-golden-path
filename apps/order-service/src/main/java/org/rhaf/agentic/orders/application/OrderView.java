package org.rhaf.agentic.orders.application;

import java.time.Instant;
import java.util.UUID;

import org.rhaf.agentic.orders.domain.Order;
import org.rhaf.agentic.orders.domain.OrderStatus;

public record OrderView(
        UUID id,
        String customerId,
        String sku,
        int quantity,
        OrderStatus status,
        Instant createdAt) {

    public static OrderView from(Order order) {
        return new OrderView(
                order.id(),
                order.customerId(),
                order.sku(),
                order.quantity(),
                order.status(),
                order.createdAt());
    }
}

