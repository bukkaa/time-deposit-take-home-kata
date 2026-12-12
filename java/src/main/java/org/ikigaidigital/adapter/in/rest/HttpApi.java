package org.ikigaidigital.adapter.in.rest;

import io.undertow.server.HttpHandler;
import io.undertow.server.RoutingHandler;
import io.undertow.server.handlers.BlockingHandler;
import io.undertow.server.handlers.PathHandler;
import io.undertow.server.handlers.resource.ClassPathResourceManager;
import io.undertow.server.handlers.resource.ResourceHandler;
import io.undertow.util.Headers;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Puts the API routes and their documentation behind one handler. */
public final class HttpApi {
    /** Must match the swagger-ui webjar version in pom.xml. */
    private static final String SWAGGER_UI = "META-INF/resources/webjars/swagger-ui/5.20.1";

    private HttpApi() {
    }

    public static HttpHandler handler(List<Route> routes) {
        RoutingHandler routing = new RoutingHandler();
        // BlockingHandler moves the request off the IO thread, as the handlers use JDBC
        routes.forEach(route -> routing.add(route.method(), route.path(), new BlockingHandler(route.handler())));
        routing.get("/swagger", resource("/swagger/index.html", "text/html; charset=utf-8"));
        routing.get("/openapi.yaml", resource("/openapi.yaml", "application/yaml"));

        ResourceHandler swaggerUi = new ResourceHandler(
            new ClassPathResourceManager(HttpApi.class.getClassLoader(), SWAGGER_UI));
        return new PathHandler(routing).addPrefixPath("/swagger-ui", swaggerUi);
    }

    private static HttpHandler resource(String path, String contentType) {
        try (InputStream stream = HttpApi.class.getResourceAsStream(path)) {
            String content = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            return exchange -> {
                exchange.getResponseHeaders().put(Headers.CONTENT_TYPE, contentType);
                exchange.getResponseSender().send(content);
            };
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
