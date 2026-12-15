package org.rhaf.agentic.fulfillment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

class FulfillmentConsumerTest {

    @Test
    void emitsFulfilledStatusForACommand() throws Exception {
        var consumer = new FulfillmentConsumer();
        consumer.mapper = new ObjectMapper().findAndRegisterModules();

        var result = consumer.fulfill("""
                {"commandType":"FulfillOrder","orderId":"0513e3dc-9f7e-4637-a688-3f0a54bb9325",
                 "customerId":"customer-1","sku":"LAPTOP-01","quantity":2,
                 "requestedAt":"2026-12-15T10:15:31Z"}
                """);

        assertEquals("OrderStatusChanged", result.eventType());
        assertEquals("FULFILLED", result.status());
        assertNotNull(result.eventId());
        assertNotNull(result.occurredAt());
    }
}
