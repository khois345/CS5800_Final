package org.example.matchinquiryservice;

import org.example.matchinquiryservice.inquiry.InquiryMessage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** UC4 Send an inquiry (FR6, FR7), against the running app with breed-service faked and RabbitMQ mocked. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class UC4SendInquiryAcceptanceTest {
    static final FakeBreedService BREED_SERVICE = FakeBreedService.start();

    @Value("${local.server.port}")
    int port;

    @MockitoBean
    RabbitTemplate rabbit;

    @DynamicPropertySource
    static void pointAtFakeBreedService(DynamicPropertyRegistry registry) {
        registry.add("breed-service.base-url", BREED_SERVICE::baseUrl);
    }

    @AfterAll
    static void stop() {
        BREED_SERVICE.close();
    }

    @Test
    void validInquiryIsCreatedPublishedAndCanBeFetched() {
        // Given a valid inquiry for beagle
        String inquiry = """
                {"breed": "beagle", "buyerName": "Ana", "email": "ana@example.com", "contactMethod": "email",
                 "message": "Do you have puppies?"}""";

        // When it is submitted
        HttpResponse<String> created = send("POST", "/api/inquiries", inquiry);

        // Then 201 is returned with an id, it is published, and it can be fetched by that id
        assertEquals(201, created.statusCode());
        String id = created.body().replaceAll(".*\"id\":(\\d+).*", "$1");
        verify(rabbit).convertAndSend(eq("inquiries"), eq(""), any(InquiryMessage.class));
        HttpResponse<String> fetched = send("GET", "/api/inquiries/" + id, null);
        assertEquals(200, fetched.statusCode());
        assertTrue(fetched.body().contains("\"buyerName\":\"Ana\""));
    }

    @Test
    void missingNameReturns400() {
        // Given a missing name
        String inquiry = """
                {"breed": "beagle", "email": "ana@example.com"}""";

        // When it is submitted
        HttpResponse<String> response = send("POST", "/api/inquiries", inquiry);

        // Then 400 "Buyer name is required"
        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("Buyer name is required"));
    }

    @Test
    void badEmailReturns400() {
        // Given the email "ana-at-mail"
        String inquiry = """
                {"breed": "beagle", "buyerName": "Ana", "email": "ana-at-mail"}""";

        // When it is submitted
        HttpResponse<String> response = send("POST", "/api/inquiries", inquiry);

        // Then 400 "Email must look like name@example.com"
        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("Email must look like name@example.com"));
    }

    @Test
    void unknownBreedReturns400() {
        // Given a breed that doesn't exist
        String inquiry = """
                {"breed": "unicorn", "buyerName": "Ana", "email": "ana@example.com"}""";

        // When it is submitted
        HttpResponse<String> response = send("POST", "/api/inquiries", inquiry);

        // Then 400 "Unknown breed: unicorn"
        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("Unknown breed: unicorn"));
    }

    @Test
    void unknownContactMethodReturns400() {
        // Given a contact method the worker can't handle
        String inquiry = """
                {"breed": "beagle", "buyerName": "Ana", "email": "ana@example.com", "contactMethod": "pigeon"}""";

        // When it is submitted
        HttpResponse<String> response = send("POST", "/api/inquiries", inquiry);

        // Then 400 "Contact method must be email or log"
        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("Contact method must be email or log"));
    }

    @Test
    void unknownInquiryIdReturns404() {
        // Given an inquiry id that doesn't exist
        // When it is fetched
        HttpResponse<String> response = send("GET", "/api/inquiries/9999", null);

        // Then 404 is returned
        assertEquals(404, response.statusCode());
    }

    private HttpResponse<String> send(String method, String path, String json) {
        try {
            HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
            if (json != null) {
                request.header("Content-Type", "application/json")
                        .method(method, HttpRequest.BodyPublishers.ofString(json));
            }
            return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }
}
