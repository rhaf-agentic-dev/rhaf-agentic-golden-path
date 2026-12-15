package org.rhaf.agentic.orders.messaging;

import java.util.concurrent.CompletionStage;

import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.rhaf.agentic.orders.application.OrderEventPublisher;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class KafkaOrderEventPublisher implements OrderEventPublisher {

    private final Emitter<OrderCreatedEvent> emitter;

    public KafkaOrderEventPublisher(@Channel("orders-created") Emitter<OrderCreatedEvent> emitter) {
        this.emitter = emitter;
    }

    @Override
    public CompletionStage<Void> publish(OrderCreatedEvent event) {
        return emitter.send(event);
    }
}

