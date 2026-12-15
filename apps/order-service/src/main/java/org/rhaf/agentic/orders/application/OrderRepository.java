package org.rhaf.agentic.orders.application;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.rhaf.agentic.orders.domain.Order;

public interface OrderRepository {

    void save(Order order);

    Optional<Order> findById(UUID orderId);

    List<Order> findRecent(int limit);
}

