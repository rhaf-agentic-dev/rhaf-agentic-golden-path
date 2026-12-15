package org.rhaf.agentic.orders.application;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.Test;
import org.rhaf.agentic.orders.domain.Order;
import org.rhaf.agentic.orders.messaging.OrderCreatedEvent;

class OrderServiceTest {

    @Test
    void createsOrderOnlyAfterEventPublicationSucceeds() {
        // Given
        var repository = new TestOrderRepository();
        var publisher = new RecordingPublisher();
        var clock = Clock.fixed(Instant.parse("2026-12-15T10:15:30Z"), ZoneOffset.UTC);
        var service = new OrderService(repository, publisher, clock);

        // When
        var result = service.create(new CreateOrderCommand("customer-1", "LAPTOP-01", 2))
                .await()
                .indefinitely();

        // Then
        assertAll(
                () -> assertEquals("customer-1", result.customerId()),
                () -> assertEquals("LAPTOP-01", result.sku()),
                () -> assertEquals(2, result.quantity()),
                () -> assertEquals(org.rhaf.agentic.orders.domain.OrderStatus.RECEIVED, result.status()),
                () -> assertEquals(1, publisher.events.size()),
                () -> assertEquals(result.id(), publisher.events.getFirst().orderId()),
                () -> assertEquals(OrderCreatedEvent.TYPE, publisher.events.getFirst().eventType()),
                () -> assertEquals(result.createdAt(), publisher.events.getFirst().occurredAt()),
                () -> assertTrue(repository.findById(result.id()).isPresent()));
    }

    private static final class RecordingPublisher implements OrderEventPublisher {

        private final List<OrderCreatedEvent> events = new ArrayList<>();

        @Override
        public CompletableFuture<Void> publish(OrderCreatedEvent event) {
            events.add(event);
            return CompletableFuture.completedFuture(null);
        }
    }

    private static final class TestOrderRepository implements OrderRepository {

        private final List<Order> orders = new ArrayList<>();

        @Override
        public void save(Order order) {
            orders.add(order);
        }

        @Override
        public Optional<Order> findById(UUID orderId) {
            return orders.stream().filter(order -> order.id().equals(orderId)).findFirst();
        }

        @Override
        public List<Order> findRecent(int limit) {
            return orders.stream()
                    .sorted(Comparator.comparing(Order::createdAt).reversed())
                    .limit(limit)
                    .toList();
        }
    }
}
