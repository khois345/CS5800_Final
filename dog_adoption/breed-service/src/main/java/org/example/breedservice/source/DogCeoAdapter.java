package org.example.breedservice.source;

import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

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
        try {
            BreedList response = http.get().uri("/breeds/list/all").retrieve().body(BreedList.class);
            return response.message().entrySet().stream()
                    .flatMap(DogCeoAdapter::names)
                    .sorted()
                    .toList();
        } catch (RestClientException e) {
            throw new BreedSourceException("Breed data is unavailable, try again later", e);
        }
    }

    @Override
    public List<String> photos(String breed, int count) {
        return List.of();
    }

    /** "retriever": ["golden"] becomes "golden retriever"; a breed with no sub-breeds keeps its name. */
    private static Stream<String> names(Map.Entry<String, List<String>> breed) {
        if (breed.getValue().isEmpty()) {
            return Stream.of(breed.getKey());
        }
        return breed.getValue().stream().map(sub -> sub + " " + breed.getKey());
    }

    /** Dog CEO's shape: {"message": {"breed": ["sub-breed", ...]}, "status": "success"}. */
    private record BreedList(Map<String, List<String>> message, String status) {
    }
}
