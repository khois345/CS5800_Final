package org.example.breedservice.source;

import java.util.List;

/** Interface (can-do): anything that can supply dog breed names and photos. */
public interface BreedSource {
    List<String> allBreeds();

    List<String> photos(String breed, int count);
}
