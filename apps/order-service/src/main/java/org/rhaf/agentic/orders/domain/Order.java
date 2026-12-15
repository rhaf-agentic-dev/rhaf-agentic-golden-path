package org.rhaf.agentic.orders.domain;

import java.time.Instant;
import java.util.UUID;

public record Order(
        UUID id,
        String customerId,
        String sku,
        int quantity,
        OrderStatus status,
        Instant createdAt) {
}

