package com.programacion.distribuida.customers.rest;

import com.programacion.distribuida.customers.dtos.PurchaseOrderDto;
import com.programacion.distribuida.customers.services.interfaces.PurchaseOrderService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@ApplicationScoped
public class PurchaseOrderRest {

    private final PurchaseOrderService orderService;

    @Inject
    public PurchaseOrderRest(PurchaseOrderService orderService) {
        this.orderService = orderService;
    }

    @GET
    public List<PurchaseOrderDto> findAll() {
        return orderService.findAll();
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Long id) {
        return orderService.findById(id)
                .map(Response::ok)
                .orElse(Response.status(Response.Status.NOT_FOUND))
                .build();
    }

    /** PUT /orders/{id}/status/SHIPPED */
    @PUT
    @Path("/{id}/status/{status}")
    public Response updateStatus(@PathParam("id") Long id, @PathParam("status") String status) {
        return orderService.updateStatus(id, status)
                .map(Response::ok)
                .orElse(Response.status(Response.Status.NOT_FOUND))
                .build();
    }
}
