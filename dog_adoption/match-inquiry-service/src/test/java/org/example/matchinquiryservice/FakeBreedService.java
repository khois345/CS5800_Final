package org.example.matchinquiryservice;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/** A tiny local HTTP server that stands in for breed-service in tests. */
public class FakeBreedService implements AutoCloseable {
    /** The same 12 breeds breed-service knows, in its JSON shape. */
    public static final String TRAITS = """
            [{"breed":"beagle","size":"medium","energy":"high","goodWithKids":true,"apartmentFriendly":false},
             {"breed":"border collie","size":"medium","energy":"high","goodWithKids":true,"apartmentFriendly":false},
             {"breed":"boxer","size":"large","energy":"high","goodWithKids":true,"apartmentFriendly":false},
             {"breed":"chihuahua","size":"small","energy":"medium","goodWithKids":false,"apartmentFriendly":true},
             {"breed":"dachshund","size":"small","energy":"medium","goodWithKids":false,"apartmentFriendly":true},
             {"breed":"french bulldog","size":"small","energy":"low","goodWithKids":true,"apartmentFriendly":true},
             {"breed":"golden retriever","size":"large","energy":"high","goodWithKids":true,"apartmentFriendly":false},
             {"breed":"husky","size":"large","energy":"high","goodWithKids":true,"apartmentFriendly":false},
             {"breed":"labrador","size":"large","energy":"high","goodWithKids":true,"apartmentFriendly":false},
             {"breed":"pug","size":"small","energy":"low","goodWithKids":true,"apartmentFriendly":true},
             {"breed":"standard poodle","size":"large","energy":"medium","goodWithKids":true,"apartmentFriendly":false},
             {"breed":"toy poodle","size":"small","energy":"medium","goodWithKids":false,"apartmentFriendly":true}]""";

    /** A few breed names, as GET /api/breeds returns them. */
    public static final String BREEDS = """
            ["affenpinscher","beagle","golden retriever","pug"]""";

    private final HttpServer server;

    private FakeBreedService(HttpServer server) {
        this.server = server;
    }

    public static FakeBreedService start() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            server.createContext("/api/traits", exchange -> {
                byte[] bytes = TRAITS.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(bytes);
                }
            });
            server.createContext("/api/breeds", exchange -> {
                byte[] bytes = BREEDS.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(bytes);
                }
            });
            server.start();
            return new FakeBreedService(server);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    public String baseUrl() {
        return "http://localhost:" + server.getAddress().getPort();
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
