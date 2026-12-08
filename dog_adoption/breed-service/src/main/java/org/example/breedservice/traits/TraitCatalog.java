package org.example.breedservice.traits;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Trait data for the breeds we know about. */
@Component
public class TraitCatalog {
    private final Map<String, Traits> traits = List.of(
            new Traits("beagle", "medium", "high", true, false),
            new Traits("border collie", "medium", "high", true, false),
            new Traits("boxer", "large", "high", true, false),
            new Traits("chihuahua", "small", "medium", false, true),
            new Traits("dachshund", "small", "medium", false, true),
            new Traits("french bulldog", "small", "low", true, true),
            new Traits("golden retriever", "large", "high", true, false),
            new Traits("husky", "large", "high", true, false),
            new Traits("labrador", "large", "high", true, false),
            new Traits("pug", "small", "low", true, true),
            new Traits("standard poodle", "large", "medium", true, false),
            new Traits("toy poodle", "small", "medium", false, true)
    ).stream().collect(Collectors.toMap(Traits::breed, Function.identity()));

    public Optional<Traits> find(String breed) {
        return Optional.ofNullable(traits.get(breed));
    }

    public List<Traits> all() {
        return traits.values().stream()
                .sorted(java.util.Comparator.comparing(Traits::breed))
                .toList();
    }
}
