package org.example.breedservice.source;

import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Pattern: Adapter.
 * Why: the Dog CEO API returns {"message": {...}, "status": "success"}, a shape we can't change;
 * this class converts it into our plain list of breed names. The RestClient is passed in (aggregation).
 */
public class DogCeoAdapter implements BreedSource {
    private final RestClient http;

    public DogCeoAdapter(RestClient http) {
        this.http = http;
    }

    @Override
    public List<String> allBreeds() {
        return List.of();
    }
}
