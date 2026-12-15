package org.rhaf.agentic.fulfillment;

import java.time.Instant;
import java.util.UUID;

public record FulfillmentCommand(
        String commandType,
        UUID orderId,
        String customerId,
        String sku,
        int quantity,
        Instant requestedAt) {
}
