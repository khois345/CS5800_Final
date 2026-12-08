package org.example.matchinquiryservice.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

/** The web page is served by breed-service (port 8081), so the browser must be allowed to POST here. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CorsTest {
    static final String PAGE_ORIGIN = "http://localhost:8081";

    @Value("${local.server.port}")
    int port;

    @Test
    void webPageMayPostQuizAndInquiries() throws IOException, InterruptedException {
        for (String path : new String[]{"/api/matches", "/api/inquiries"}) {
            HttpResponse<String> response = preflight(path);

            assertEquals(200, response.statusCode(), path);
            assertEquals(PAGE_ORIGIN, response.headers().firstValue("Access-Control-Allow-Origin").orElse(""), path);
        }
    }

    private HttpResponse<String> preflight(String path) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .method("OPTIONS", HttpRequest.BodyPublishers.noBody())
                .header("Origin", PAGE_ORIGIN)
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "content-type")
                .build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }
}
