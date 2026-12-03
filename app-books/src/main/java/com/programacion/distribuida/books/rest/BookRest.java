package com.programacion.distribuida.books.rest;

import com.programacion.distribuida.books.dtos.BookDto;
import com.programacion.distribuida.books.services.interfaces.BookService;
import io.smallrye.stork.Stork;
import io.smallrye.stork.api.Service;
import io.smallrye.stork.api.ServiceInstance;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

@Path("/books")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@ApplicationScoped
@Transactional
public class BookRest {

    private final BookService bookService;

    @Inject
    public BookRest(BookService bookService) {
        this.bookService = bookService;
    }

    @GET
    public List<BookDto> findAll() {
        return bookService.findAll();
    }

    @GET
    @Path("/{isbn}")
    public Response findById(@PathParam("isbn") String isbn) {
        return bookService.findByIdOptional(isbn)
                .map(Response::ok)
                .orElse(Response.status(Response.Status.NOT_FOUND))
                .build();
    }

    @GET
    @Path("/test")
    @Produces(MediaType.TEXT_PLAIN)
    public String test() {
        Stork stork = Stork.getInstance();

        // Imprimir el contenido del registro de servicios
        Map<String, Service> services = stork.getServices();

        services.forEach((name, service) -> {
            System.out.println("Service name: " + name);
            service.getInstances().subscribe().with(list -> {
                for (var it : list) {
                    System.out.println("Instancia " + it.getHost() + ":" + it.getPort());
                }
            });
        });

        // Buscar un solo servicio: authors-api
        Service service = stork.getService("authors-api");

        List<ServiceInstance> instancias = service.getInstances()
                .await()
                .indefinitely();

        ServiceInstance serviceInstancia = service.getLoadBalancer()
                .selectServiceInstance(instancias);

        String resultado = "Instancia seleccionada: " + serviceInstancia.getHost() + ":" + serviceInstancia.getPort();
        System.out.println(resultado);

        return resultado;
    }
}
