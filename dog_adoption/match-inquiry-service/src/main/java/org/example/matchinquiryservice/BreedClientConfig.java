package org.example.matchinquiryservice;

import org.example.matchinquiryservice.web.BreedClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class BreedClientConfig {

    @Bean
    public BreedClient breedClient(@Value("${breed-service.base-url}") String baseUrl) {
        return new BreedClient(RestClient.builder().baseUrl(baseUrl).build());
    }
}
