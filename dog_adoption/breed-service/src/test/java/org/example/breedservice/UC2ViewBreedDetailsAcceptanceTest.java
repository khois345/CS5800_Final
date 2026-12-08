package org.example.breedservice;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

/** UC2 View breed details (FR2, FR3), against the running app with Dog CEO faked. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UC2ViewBreedDetailsAcceptanceTest {
    static final FakeDogCeo DOG_CEO = FakeDogCeo.start();
    static final String PHOTOS = """
            {"message": ["https://images.dog.ceo/1.jpg", "https://images.dog.ceo/2.jpg", "https://images.dog.ceo/3.jpg"], "status": "success"}""";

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

    @BeforeEach
    void dogCeoKnowsTwoBreeds() {
        DOG_CEO.respond(404, "");
        DOG_CEO.respondTo("/breeds/list/all", 200, """
                {"message": {"beagle": [], "affenpinscher": []}, "status": "success"}""");
    }

    @Test
    void knownBreedShowsPhotosAndTraits() {
        // Given a breed we have traits for
        DOG_CEO.respondTo("/breed/beagle/images/random/3", 200, PHOTOS);

        // When its details are requested
        HttpResponse<String> response = get("/api/breeds/beagle");

        // Then up to 3 photos and its traits are returned
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("https://images.dog.ceo/3.jpg"));
        assertTrue(response.body().contains("\"goodWithKids\":true"));
    }

    @Test
    void breedWithoutTraitDataShowsPhotosAndUnknownTraits() {
        // Given a breed with no trait data
        DOG_CEO.respondTo("/breed/affenpinscher/images/random/3", 200, PHOTOS);

        // When its details are requested
        HttpResponse<String> response = get("/api/breeds/affenpinscher");

        // Then photos are returned and traits are marked unknown
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("https://images.dog.ceo/1.jpg"));
        assertTrue(response.body().contains("\"traits\":null"));
    }

    @Test
    void unknownBreedReturns404() {
        // Given an unknown breed name
        // When its details are requested
        HttpResponse<String> response = get("/api/breeds/unicorn");

        // Then 404 "Unknown breed: unicorn" is returned
        assertEquals(404, response.statusCode());
        assertTrue(response.body().contains("Unknown breed: unicorn"));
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
