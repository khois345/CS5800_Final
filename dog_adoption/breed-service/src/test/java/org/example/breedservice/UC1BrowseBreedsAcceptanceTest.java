package org.example.breedservice;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

/** UC1 Browse breeds (FR1, FR3), against the running app with Dog CEO faked. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD) // fresh cache per test
class UC1BrowseBreedsAcceptanceTest {
    static final FakeDogCeo DOG_CEO = FakeDogCeo.start();
    static final String THREE_BREEDS = """
            {"message": {"husky": [], "retriever": ["golden"], "beagle": []}, "status": "success"}""";

    @Value("${local.server.port}")
    int port;

    @DynamicPropertySource
    static void pointAtFakeDogCeo(DynamicPropertyRegistry registry) {
        registry.add("dogceo.base-url", DOG_CEO::baseUrl);
    }

    @AfterAll
    static void stop() {
        DOG_CEO.close();
    }

    @Test
    void breedListIsSortedByName() {
        // Given Dog CEO returns its breed list
        DOG_CEO.respond(200, THREE_BREEDS);

        // When the owner opens the breed list
        HttpResponse<String> response = get("/api/breeds");

        // Then all breeds are shown sorted by name
        assertEquals(200, response.statusCode());
        assertEquals("[\"beagle\",\"golden retriever\",\"husky\"]", response.body());
    }

    @Test
    void searchShowsOnlyMatchingBreeds() {
        // Given Dog CEO returns its breed list
        DOG_CEO.respond(200, THREE_BREEDS);

        // When the owner searches for "RET"
        HttpResponse<String> response = get("/api/breeds?search=RET");

        // Then only breeds containing it are shown, ignoring case
        assertEquals("[\"golden retriever\"]", response.body());
    }

    @Test
    void secondRequestDoesNotCallDogCeoAgain() {
        // Given the breed list was loaded once
        DOG_CEO.respond(200, THREE_BREEDS);
        get("/api/breeds");

        // When it is requested again
        get("/api/breeds");

        // Then Dog CEO is not called a second time
        assertEquals(1, DOG_CEO.calls());
    }

    @Test
    void dogCeoDownReturns503() {
        // Given Dog CEO is failing
        DOG_CEO.respond(500, "");

        // When the owner opens the breed list
        HttpResponse<String> response = get("/api/breeds");

        // Then the API returns 503 with a clear message
        assertEquals(503, response.statusCode());
        assertTrue(response.body().contains("Breed data is unavailable, try again later"));
    }

    private HttpResponse<String> get(String path) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).build();
            return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }
}
