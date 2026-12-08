package org.example.breedservice.traits;

import org.springframework.stereotype.Component;

import java.util.Optional;

/** Trait data for the breeds we know about. */
@Component
public class TraitCatalog {

    public Optional<Traits> find(String breed) {
        return Optional.empty();
    }
}
