package com.programacion.distribuida.customers.rest;

import jakarta.persistence.OptimisticLockException;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.util.Map;

/**
 * Traduce excepciones de negocio a respuestas HTTP.
 */
public class ErrorMappers {

    @ServerExceptionMapper
    public Response badRequest(IllegalArgumentException ex) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("error", ex.getMessage()))
                .build();
    }

    @ServerExceptionMapper
    public Response conflict(IllegalStateException ex) {
        return Response.status(Response.Status.CONFLICT)
                .entity(Map.of("error", ex.getMessage()))
                .build();
    }

    @ServerExceptionMapper
    public Response optimisticLock(OptimisticLockException ex) {
        return Response.status(Response.Status.CONFLICT)
                .entity(Map.of("error", "El registro fue modificado por otra transaccion"))
                .build();
    }
}
