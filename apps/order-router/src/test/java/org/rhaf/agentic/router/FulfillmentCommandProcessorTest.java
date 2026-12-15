package org.rhaf.agentic.router;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.apache.camel.impl.DefaultCamelContext;
import org.apache.camel.support.DefaultExchange;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

class FulfillmentCommandProcessorTest {

    @Test
    void convertsAValidOrderEventToAFulfillmentCommand() throws Exception {
        var exchange = new DefaultExchange(new DefaultCamelContext());
        exchange.getMessage().setBody("""
                {"eventId":"c3491388-4148-4ff7-952e-7b27f815df53","eventType":"OrderCreated",
                 "orderId":"0513e3dc-9f7e-4637-a688-3f0a54bb9325","customerId":"customer-1",
                 "sku":"LAPTOP-01","quantity":2,"occurredAt":"2026-12-15T10:15:30Z"}
                """);

        new FulfillmentCommandProcessor().process(exchange);

        var command = new ObjectMapper().readTree(exchange.getMessage().getBody(String.class));
        assertEquals("FulfillOrder", command.get("commandType").asText());
        assertEquals("0513e3dc-9f7e-4637-a688-3f0a54bb9325", command.get("orderId").asText());
        assertEquals(2, command.get("quantity").asInt());
    }
}
