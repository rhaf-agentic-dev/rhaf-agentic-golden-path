package org.rhaf.agentic.orders.rest;

import java.net.URI;
import java.util.UUID;

import org.rhaf.agentic.orders.application.OrderService;

import io.smallrye.mutiny.Uni;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/orders")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class OrderResource {

    private final OrderService orderService;

    public OrderResource(OrderService orderService) {
        this.orderService = orderService;
    }

    @POST
    @RolesAllowed("order:create")
    public Uni<Response> create(@Valid CreateOrderRequest request) {
        return orderService.create(request.toCommand())
                .map(order -> Response.created(URI.create("/orders/" + order.id()))
                        .entity(order)
                        .build());
    }

    @GET
    @Path("/{orderId}")
    @RolesAllowed("order:read")
    public Response get(@PathParam("orderId") UUID orderId) {
        return Response.ok(orderService.get(orderId)).build();
    }
}

