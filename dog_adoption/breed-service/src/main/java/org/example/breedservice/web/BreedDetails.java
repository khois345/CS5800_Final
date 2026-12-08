package org.example.breedservice.web;

import org.example.breedservice.traits.Traits;

import java.util.List;
import java.util.Optional;

public record BreedDetails(String name, List<String> photos, Optional<Traits> traits) {
}
