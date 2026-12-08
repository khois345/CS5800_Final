package org.example.breedservice.source;

import java.util.List;

/** Interface (can-do): anything that can supply dog breed names. */
public interface BreedSource {
    List<String> allBreeds();
}
