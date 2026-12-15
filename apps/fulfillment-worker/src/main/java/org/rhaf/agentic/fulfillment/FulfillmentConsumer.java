package org.rhaf.agentic.fulfillment;

import java.time.Clock;
import java.util.UUID;

import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.eclipse.microprofile.reactive.messaging.Outgoing;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class FulfillmentConsumer {

    @Inject
    ObjectMapper mapper;

    private final Clock clock = Clock.systemUTC();

    @Incoming("fulfillment-commands")
    @Outgoing("order-status")
    public OrderStatusEvent fulfill(String payload) throws Exception {
        var command = mapper.readValue(payload, FulfillmentCommand.class);
        return new OrderStatusEvent(UUID.randomUUID(), "OrderStatusChanged", command.orderId(),
                "FULFILLED", clock.instant());
    }
}
