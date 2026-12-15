package org.rhaf.agentic.orders.mcp;

import java.util.List;
import java.util.UUID;

import org.rhaf.agentic.orders.application.CreateOrderCommand;
import org.rhaf.agentic.orders.application.OrderService;
import org.rhaf.agentic.orders.application.OrderView;

import io.quarkiverse.mcp.server.Tool;
import io.quarkiverse.mcp.server.ToolArg;
import io.smallrye.mutiny.Uni;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class OrderTools {

    private final OrderService orderService;

    public OrderTools(OrderService orderService) {
        this.orderService = orderService;
    }

    @Tool(name = "create_order", description = "Create one order and publish its order-created event", structuredContent = true)
    @RolesAllowed("agent:order:create")
    public Uni<OrderView> createOrder(
            @ToolArg(description = "Customer identifier") String customerId,
            @ToolArg(description = "Product stock-keeping unit") String sku,
            @ToolArg(description = "Whole number of units, at least one") int quantity) {
        return orderService.create(new CreateOrderCommand(customerId, sku, quantity));
    }

    @Tool(name = "get_order_status", description = "Get one order and its current status", structuredContent = true)
    @RolesAllowed("agent:order:read")
    public OrderView getOrderStatus(@ToolArg(description = "Order identifier") UUID orderId) {
        return orderService.get(orderId);
    }

    @Tool(name = "list_recent_orders", description = "List up to twenty most recently created orders", structuredContent = true)
    @RolesAllowed("agent:order:read")
    public List<OrderView> listRecentOrders(
            @ToolArg(description = "Maximum number of orders", defaultValue = "10") int limit) {
        return orderService.recent(Math.max(1, Math.min(limit, 20)));
    }
}

