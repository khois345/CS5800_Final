package org.example.matchinquiryservice.web;

import org.example.matchinquiryservice.FakeBreedService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;

public class BreedClientTest {
    private final FakeBreedService breedService = FakeBreedService.start();

    @AfterEach
    void stop() {
        breedService.close();
    }

    @Test
    void traitsReadsBreedServiceJson() {
        BreedClient client = new BreedClient(RestClient.create(breedService.baseUrl()));

        var traits = client.traits();

        assertEquals(12, traits.size());
        assertEquals("beagle", traits.get(0).breed());
        assertTrue(traits.get(0).goodWithKids());
    }

    @Test
    void existsChecksTheBreedList() {
        BreedClient client = new BreedClient(RestClient.create(breedService.baseUrl()));

        assertTrue(client.exists("affenpinscher"));
        assertFalse(client.exists("unicorn"));
    }
}
