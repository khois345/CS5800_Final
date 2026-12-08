package org.example.matchinquiryservice.web;

import org.example.matchinquiryservice.match.Traits;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;

import java.util.List;

/** Synchronous REST calls to breed-service. */
public class BreedClient {
    private final RestClient http;

    public BreedClient(RestClient http) {
        this.http = http;
    }

    public List<Traits> traits() {
        return http.get().uri("/api/traits").retrieve().body(new ParameterizedTypeReference<List<Traits>>() {
        });
    }

    public boolean exists(String breed) {
        List<String> names = http.get().uri("/api/breeds").retrieve()
                .body(new ParameterizedTypeReference<List<String>>() {
                });
        return names.contains(breed);
    }
}
