package org.rhaf.agentic.orders.rest;

import org.rhaf.agentic.orders.domain.OrderNotFoundException;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class OrderNotFoundMapper implements ExceptionMapper<OrderNotFoundException> {

    @Override
    public Response toResponse(OrderNotFoundException exception) {
        return Response.status(Response.Status.NOT_FOUND)
                .type("application/problem+json")
                .entity(new Problem("Order not found", 404, exception.getMessage()))
                .build();
    }

    record Problem(String title, int status, String detail) {
    }
}

