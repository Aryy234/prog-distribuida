package com.programacion.distribuida.customers.clients;

import com.programacion.distribuida.customers.dtos.BookDto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/**
 * Cliente REST hacia app-books. La URL 'stork://books-api' la resuelve Stork:
 * descubre las instancias registradas en Consul y aplica balanceo round-robin.
 */
@Path("/books")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RegisterRestClient(baseUri = "stork://books-api")
@ApplicationScoped
public interface BookRestClient {

    @GET
    @Path("/{isbn}")
    BookDto findByIsbn(@PathParam("isbn") String isbn);
}
