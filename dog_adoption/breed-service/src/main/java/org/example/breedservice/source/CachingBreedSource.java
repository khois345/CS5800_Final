package org.example.breedservice.source;

import java.util.List;

/**
 * Pattern: Proxy.
 * Why: same interface as the real source, but keeps the breed list after the first call,
 * so repeat requests skip the slow network call. The real source is passed in (aggregation).
 */
public class CachingBreedSource implements BreedSource {
    private final BreedSource real;

    public CachingBreedSource(BreedSource real) {
        this.real = real;
    }

    @Override
    public List<String> allBreeds() {
        return real.allBreeds();
    }
}
