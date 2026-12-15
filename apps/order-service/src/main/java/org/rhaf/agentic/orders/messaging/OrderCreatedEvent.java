package org.rhaf.agentic.orders.messaging;

import java.time.Instant;
import java.util.UUID;

import org.rhaf.agentic.orders.domain.Order;

public record OrderCreatedEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        UUID orderId,
        String customerId,
        String sku,
        int quantity) {

    public static final String TYPE = "order.created.v1";

    public static OrderCreatedEvent from(Order order, UUID eventId) {
        return new OrderCreatedEvent(
                eventId,
                TYPE,
                order.createdAt(),
                order.id(),
                order.customerId(),
                order.sku(),
                order.quantity());
    }
}

