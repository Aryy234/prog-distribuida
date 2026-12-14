package com.programacion.distribuida.customers.rest;

import com.programacion.distribuida.customers.dtos.CreateOrderDto;
import com.programacion.distribuida.customers.dtos.CustomerDto;
import com.programacion.distribuida.customers.dtos.PurchaseOrderDto;
import com.programacion.distribuida.customers.services.interfaces.CustomerService;
import com.programacion.distribuida.customers.services.interfaces.PurchaseOrderService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.util.List;

@Path("/customers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@ApplicationScoped
public class CustomerRest {

    private final CustomerService customerService;
    private final PurchaseOrderService orderService;

    @Inject
    public CustomerRest(CustomerService customerService, PurchaseOrderService orderService) {
        this.customerService = customerService;
        this.orderService = orderService;
    }

    @GET
    public List<CustomerDto> findAll() {
        return customerService.findAll();
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Long id) {
        return customerService.findById(id)
                .map(Response::ok)
                .orElse(Response.status(Response.Status.NOT_FOUND))
                .build();
    }

    @POST
    public Response create(CustomerDto dto) {
        CustomerDto created = customerService.create(dto);
        return Response.created(URI.create("/customers/" + created.getId()))
                .entity(created)
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, CustomerDto dto) {
        return customerService.update(id, dto)
                .map(Response::ok)
                .orElse(Response.status(Response.Status.NOT_FOUND))
                .build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        return customerService.delete(id)
                ? Response.noContent().build()
                : Response.status(Response.Status.NOT_FOUND).build();
    }

    //---- Ordenes del cliente ----

    @GET
    @Path("/{id}/orders")
    public Response findOrders(@PathParam("id") Long id) {
        if (customerService.findById(id).isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(orderService.findByCustomer(id)).build();
    }

    @POST
    @Path("/{id}/orders")
    public Response createOrder(@PathParam("id") Long id, CreateOrderDto request) {
        return orderService.create(id, request)
                .map(o -> Response.created(URI.create("/orders/" + o.getId())).entity(o))
                .orElse(Response.status(Response.Status.NOT_FOUND))
                .build();
    }
}
