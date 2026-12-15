package org.rhaf.agentic.orders.application;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.rhaf.agentic.orders.domain.Order;
import org.rhaf.agentic.orders.domain.OrderNotFoundException;
import org.rhaf.agentic.orders.domain.OrderStatus;
import org.rhaf.agentic.orders.messaging.OrderCreatedEvent;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class OrderService {

    private final OrderRepository repository;
    private final OrderEventPublisher eventPublisher;
    private final Clock clock;

    @Inject
    public OrderService(OrderRepository repository, OrderEventPublisher eventPublisher) {
        this(repository, eventPublisher, Clock.systemUTC());
    }

    OrderService(OrderRepository repository, OrderEventPublisher eventPublisher, Clock clock) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    public Uni<OrderView> create(CreateOrderCommand command) {
        var createdAt = Instant.now(clock);
        var order = new Order(
                UUID.randomUUID(),
                command.customerId(),
                command.sku(),
                command.quantity(),
                OrderStatus.RECEIVED,
                createdAt);
        var event = OrderCreatedEvent.from(order, UUID.randomUUID());

        return Uni.createFrom()
                .completionStage(eventPublisher.publish(event))
                .invoke(() -> repository.save(order))
                .replaceWith(OrderView.from(order));
    }

    public OrderView get(UUID orderId) {
        return repository.findById(orderId)
                .map(OrderView::from)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    public List<OrderView> recent(int limit) {
        return repository.findRecent(limit).stream()
                .map(OrderView::from)
                .toList();
    }
}

