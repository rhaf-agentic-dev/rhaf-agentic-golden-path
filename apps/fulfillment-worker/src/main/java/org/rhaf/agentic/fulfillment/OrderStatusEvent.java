package org.rhaf.agentic.fulfillment;

import java.time.Instant;
import java.util.UUID;

public record OrderStatusEvent(
        UUID eventId,
        String eventType,
        UUID orderId,
        String status,
        Instant occurredAt) {
}
