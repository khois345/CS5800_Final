package org.example.matchinquiryservice.web;

import org.example.matchinquiryservice.match.Traits;
import org.springframework.web.client.RestClient;

import java.util.List;

/** Synchronous REST calls to breed-service. */
public class BreedClient {
    private final RestClient http;

    public BreedClient(RestClient http) {
        this.http = http;
    }

    public List<Traits> traits() {
        return List.of();
    }
}
