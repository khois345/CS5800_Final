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
        try {
            PhotoList response = http.get().uri("/breed/" + path(breed) + "/images/random/" + count)
                    .retrieve().body(PhotoList.class);
            return response.message();
        } catch (RestClientException e) {
            throw new BreedSourceException("Breed data is unavailable, try again later", e);
        }
    }

    /** Our "golden retriever" is Dog CEO's "retriever/golden". */
    private static String path(String breed) {
        String[] words = breed.split(" ");
        return words.length == 2 ? words[1] + "/" + words[0] : breed;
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

    /** Dog CEO's shape: {"message": ["https://images.dog.ceo/...jpg", ...], "status": "success"}. */
    private record PhotoList(List<String> message, String status) {
    }
}
