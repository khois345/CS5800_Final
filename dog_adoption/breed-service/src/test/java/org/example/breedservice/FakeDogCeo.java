package org.example.breedservice;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

/** A tiny local HTTP server that stands in for the Dog CEO API in tests. */
public class FakeDogCeo implements AutoCloseable {
    private final HttpServer server;
    private final AtomicInteger calls = new AtomicInteger();
    private volatile int status = 200;
    private volatile String body = "";

    private FakeDogCeo(HttpServer server) {
        this.server = server;
    }

    public static FakeDogCeo start() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            FakeDogCeo fake = new FakeDogCeo(server);
            server.createContext("/", exchange -> {
                fake.calls.incrementAndGet();
                byte[] bytes = fake.body.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(fake.status, bytes.length);
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(bytes);
                }
            });
            server.start();
            return fake;
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    public void respond(int status, String body) {
        this.status = status;
        this.body = body;
        calls.set(0);
    }

    public int calls() {
        return calls.get();
    }

    public String baseUrl() {
        return "http://localhost:" + server.getAddress().getPort();
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
