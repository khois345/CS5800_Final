package org.example.matchinquiryservice;

import org.junit.jupiter.api.AfterAll;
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

/** UC3 Take the quiz (FR4, FR5), against the running app with breed-service faked. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class UC3TakeQuizAcceptanceTest {
    static final FakeBreedService BREED_SERVICE = FakeBreedService.start();

    @Value("${local.server.port}")
    int port;

    @DynamicPropertySource
    static void pointAtFakeBreedService(DynamicPropertyRegistry registry) {
        registry.add("breed-service.base-url", BREED_SERVICE::baseUrl);
    }

    @AfterAll
    static void stop() {
        BREED_SERVICE.close();
    }

    @Test
    void apartmentPriorityPutsAnApartmentFriendlyBreedFirst() {
        // Given an apartment, low activity, no kids, and "apartment living" matters most
        String answers = """
                {"home": "apartment", "activity": "low", "kids": false, "priority": "apartment"}""";

        // When the quiz is submitted
        HttpResponse<String> response = post(answers);

        // Then 3 breeds are returned, best first, and the top one is apartment friendly
        assertEquals(200, response.statusCode());
        assertEquals(3, count(response.body(), "\"breed\""));
        assertTrue(response.body().startsWith("[{\"breed\":\"french bulldog\"")
                || response.body().startsWith("[{\"breed\":\"pug\""));
    }

    @Test
    void activityPriorityPutsAHighEnergyBreedFirst() {
        // Given a house, high activity, and "activity" matters most
        String answers = """
                {"home": "house", "activity": "high", "kids": false, "priority": "activity"}""";

        // When the quiz is submitted
        HttpResponse<String> response = post(answers);

        // Then the top breed has high energy
        String top = response.body().substring(0, response.body().indexOf("}"));
        assertTrue(top.matches(".*\"breed\":\"(beagle|border collie|boxer|golden retriever|husky|labrador)\".*"), top);
    }

    @Test
    void sizePriorityPutsABreedOfThatSizeFirst() {
        // Given a house, medium activity, small dogs preferred, and "size" matters most
        String answers = """
                {"home": "house", "activity": "medium", "kids": false, "size": "small", "priority": "size"}""";

        // When the quiz is submitted
        HttpResponse<String> response = post(answers);

        // Then the top breed is small with medium energy
        assertEquals(200, response.statusCode());
        assertTrue(response.body().startsWith("[{\"breed\":\"chihuahua\""));
    }

    @Test
    void kidsPriorityReturnsOnlyBreedsGoodWithKids() {
        // Given young kids and "kids" matters most
        String answers = """
                {"home": "house", "activity": "low", "kids": true, "priority": "kids"}""";

        // When the quiz is submitted
        HttpResponse<String> response = post(answers);

        // Then every returned breed is good with kids
        assertEquals(200, response.statusCode());
        assertEquals(3, count(response.body(), "\"breed\""));
        for (String notGoodWithKids : new String[]{"chihuahua", "dachshund", "toy poodle"}) {
            assertFalse(response.body().contains(notGoodWithKids), notGoodWithKids);
        }
    }

    @Test
    void unknownAnswerReturns400NamingIt() {
        // Given an unknown answer
        String answers = """
                {"home": "boat", "activity": "low", "kids": false, "priority": "apartment"}""";

        // When the quiz is submitted
        HttpResponse<String> response = post(answers);

        // Then 400 names the bad answer
        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("home must be apartment or house"));
    }

    private static int count(String text, String part) {
        return text.split(part, -1).length - 1;
    }

    private HttpResponse<String> post(String json) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/matches"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }
}
