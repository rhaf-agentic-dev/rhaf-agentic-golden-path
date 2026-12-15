package org.rhaf.agentic.orders.infrastructure;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.rhaf.agentic.orders.application.OrderRepository;
import org.rhaf.agentic.orders.domain.Order;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class InMemoryOrderRepository implements OrderRepository {

    private final ConcurrentHashMap<UUID, Order> orders = new ConcurrentHashMap<>();

    @Override
    public void save(Order order) {
        orders.put(order.id(), order);
    }

    @Override
    public Optional<Order> findById(UUID orderId) {
        return Optional.ofNullable(orders.get(orderId));
    }

    @Override
    public List<Order> findRecent(int limit) {
        return orders.values().stream()
                .sorted(Comparator.comparing(Order::createdAt).reversed())
                .limit(limit)
                .toList();
    }
}

