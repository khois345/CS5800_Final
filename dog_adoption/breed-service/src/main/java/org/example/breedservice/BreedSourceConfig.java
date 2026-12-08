package org.example.breedservice;

import org.example.breedservice.source.BreedSource;
import org.example.breedservice.source.CachingBreedSource;
import org.example.breedservice.source.DogCeoAdapter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class BreedSourceConfig {

    /** The controller gets the caching proxy, which wraps the Dog CEO adapter. */
    @Bean
    public BreedSource breedSource(@Value("${dogceo.base-url}") String baseUrl) {
        return new CachingBreedSource(new DogCeoAdapter(RestClient.builder().baseUrl(baseUrl).build()));
    }
}
