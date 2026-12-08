package org.example.breedservice;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/** A tiny local HTTP server that stands in for the Dog CEO API in tests. */
public class FakeDogCeo implements AutoCloseable {
    private final HttpServer server;
    private final Map<String, Answer> answers = new ConcurrentHashMap<>();
    private final List<String> paths = new CopyOnWriteArrayList<>();
    private volatile Answer fallback = new Answer(200, "");

    private record Answer(int status, String body) {
    }

    private FakeDogCeo(HttpServer server) {
        this.server = server;
    }

    public static FakeDogCeo start() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            FakeDogCeo fake = new FakeDogCeo(server);
            server.createContext("/", fake::answer);
            server.start();
            return fake;
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Every path gets this answer, unless respondTo set one for it. Also clears what was recorded. */
    public void respond(int status, String body) {
        fallback = new Answer(status, body);
        answers.clear();
        paths.clear();
    }

    public void respondTo(String path, int status, String body) {
        answers.put(path, new Answer(status, body));
    }

    public int calls() {
        return paths.size();
    }

    public List<String> paths() {
        return paths;
    }

    public String baseUrl() {
        return "http://localhost:" + server.getAddress().getPort();
    }

    @Override
    public void close() {
        server.stop(0);
    }

    private void answer(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        paths.add(path);
        Answer answer = answers.getOrDefault(path, fallback);
        byte[] bytes = answer.body().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(answer.status(), bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
