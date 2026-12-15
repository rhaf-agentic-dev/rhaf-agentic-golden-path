package org.rhaf.agentic.router;

import java.time.Instant;
import java.util.LinkedHashMap;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

final class FulfillmentCommandProcessor implements Processor {

    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

    @Override
    public void process(Exchange exchange) throws Exception {
        var event = mapper.readValue(exchange.getMessage().getBody(String.class),
                new TypeReference<LinkedHashMap<String, Object>>() {});
        var command = new LinkedHashMap<String, Object>();
        command.put("commandType", "FulfillOrder");
        command.put("orderId", event.get("orderId"));
        command.put("customerId", event.get("customerId"));
        command.put("sku", event.get("sku"));
        command.put("quantity", event.get("quantity"));
        command.put("requestedAt", Instant.now().toString());
        exchange.getMessage().setHeader("orderId", event.get("orderId"));
        exchange.getMessage().setBody(mapper.writeValueAsString(command));
    }
}
