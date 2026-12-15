package org.rhaf.agentic.orders.application;

import java.util.concurrent.CompletionStage;

import org.rhaf.agentic.orders.messaging.OrderCreatedEvent;

public interface OrderEventPublisher {

    CompletionStage<Void> publish(OrderCreatedEvent event);
}

