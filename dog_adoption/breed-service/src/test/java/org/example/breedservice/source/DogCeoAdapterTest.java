package org.example.breedservice.source;

import org.example.breedservice.FakeDogCeo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DogCeoAdapterTest {
    private final FakeDogCeo dogCeo = FakeDogCeo.start();

    @AfterEach
    void stop() {
        dogCeo.close();
    }

    @Test
    void allBreedsTurnsDogCeoJsonIntoSortedNames() {
        dogCeo.respond(200, """
                {"message": {"husky": [], "retriever": ["golden", "flatcoated"], "beagle": []}, "status": "success"}""");
        DogCeoAdapter adapter = new DogCeoAdapter(RestClient.create(dogCeo.baseUrl()));

        List<String> breeds = adapter.allBreeds();

        assertEquals(List.of("beagle", "flatcoated retriever", "golden retriever", "husky"), breeds);
    }

    @Test
    void photosAsksForTheSubBreedPathAndReturnsTheLinks() {
        dogCeo.respond(200, """
                {"message": ["https://images.dog.ceo/a.jpg", "https://images.dog.ceo/b.jpg"], "status": "success"}""");
        DogCeoAdapter adapter = new DogCeoAdapter(RestClient.create(dogCeo.baseUrl()));

        List<String> photos = adapter.photos("golden retriever", 2);

        assertEquals(List.of("https://images.dog.ceo/a.jpg", "https://images.dog.ceo/b.jpg"), photos);
        assertEquals(List.of("/breed/retriever/golden/images/random/2"), dogCeo.paths());
    }

    @Test
    void unreachableDogCeoThrowsBreedSourceException() {
        DogCeoAdapter adapter = new DogCeoAdapter(RestClient.create("http://localhost:1"));

        assertThrows(BreedSourceException.class, adapter::allBreeds);
    }
}
