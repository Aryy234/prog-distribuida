package com.programacion.distribuida.customers.rest;

import io.smallrye.stork.Stork;
import io.smallrye.stork.api.Service;
import io.smallrye.stork.api.ServiceInstance;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigProvider;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Endpoints de diagnostico: configuracion (MicroProfile Config) y Stork.
 */
@Path("/test")
@Produces(MediaType.APPLICATION_JSON)
public class TestConfigRest {

    @Inject
    @ConfigProperty(name = "app.name")
    String appName;

    @Inject
    @ConfigProperty(name = "quarkus.http.port", defaultValue = "8090")
    Integer port;

    @GET
    @Path("/config")
    public Map<String, Object> config() {
        Config config = ConfigProvider.getConfig();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("app.name", appName);
        result.put("app.title", config.getOptionalValue("app.title", String.class).orElse("(no definido)"));
        result.put("quarkus.http.port", port);
        result.put("consul", config.getValue("consul.host", String.class) + ":" + config.getValue("consul.port", Integer.class));

        List<String> sources = new java.util.ArrayList<>();
        config.getConfigSources().forEach(s -> sources.add("[%5d] %s".formatted(s.getOrdinal(), s.getName())));
        result.put("configSources", sources);
        return result;
    }

    /** Muestra las instancias de app-books descubiertas en Consul y la elegida por el balanceador. */
    @GET
    @Path("/stork")
    public Map<String, Object> stork() {
        Service service = Stork.getInstance().getService("books-api");

        List<ServiceInstance> instancias = service.getInstances().await().indefinitely();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("instancias", instancias.stream().map(i -> i.getHost() + ":" + i.getPort()).toList());

        if (!instancias.isEmpty()) {
            ServiceInstance elegida = service.getLoadBalancer().selectServiceInstance(instancias);
            result.put("seleccionada", elegida.getHost() + ":" + elegida.getPort());
        }
        return result;
    }
}
