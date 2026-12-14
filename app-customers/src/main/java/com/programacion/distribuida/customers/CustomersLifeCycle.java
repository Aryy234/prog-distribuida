package com.programacion.distribuida.customers;

import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;
import io.vertx.core.Vertx;
import io.vertx.ext.consul.ConsulClient;
import io.vertx.ext.consul.ConsulClientOptions;
import io.vertx.ext.consul.ServiceOptions;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.InetAddress;
import java.util.List;
import java.util.UUID;

/**
 * Registro dinamico del microservicio en Consul al arrancar
 * y des-registro al detenerse.
 */
@ApplicationScoped
public class CustomersLifeCycle {

    @Inject
    @ConfigProperty(name = "consul.host", defaultValue = "127.0.0.1")
    String consulHost;

    @Inject
    @ConfigProperty(name = "consul.port", defaultValue = "8500")
    Integer consulPort;

    @Inject
    @ConfigProperty(name = "quarkus.http.port", defaultValue = "8090")
    Integer appPort;

    @Inject
    @ConfigProperty(name = "app.name", defaultValue = "app-customers")
    String appName;

    String serviceId;

    private ConsulClient consulClient(Vertx vertx) {
        ConsulClientOptions options = new ConsulClientOptions()
                .setHost(consulHost)
                .setPort(consulPort);
        return ConsulClient.create(vertx, options);
    }

    public void init(@Observes StartupEvent event, Vertx vertx) {
        System.out.println("CustomersLifeCycle.init() called");

        try {
            String ipAddress = InetAddress.getLocalHost().getHostAddress();
            serviceId = UUID.randomUUID().toString();

            ServiceOptions serviceOptions = new ServiceOptions()
                    .setName(appName)
                    .setId(serviceId)
                    .setAddress(ipAddress)
                    .setPort(appPort)
                    .setTags(List.of("customers", "quarkus"));

            consulClient(vertx).registerService(serviceOptions)
                    .onSuccess(it -> System.out.printf("Registrado en Consul: %s [%s] %s:%d%n",
                            appName, serviceId, ipAddress, appPort))
                    .onFailure(err -> System.out.println("Error registrando en Consul: " + err.getMessage()));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void destroy(@Observes ShutdownEvent event, Vertx vertx) {
        System.out.println("CustomersLifeCycle.destroy() called");

        if (serviceId != null) {
            consulClient(vertx).deregisterService(serviceId);
        }
    }
}
