package org.example.breedservice.source;

import java.util.List;

/**
 * Pattern: Proxy.
 * Why: same interface as the real source, but keeps the breed list after the first call,
 * so repeat requests skip the slow network call. The real source is passed in (aggregation).
 */
public class CachingBreedSource implements BreedSource {
    private final BreedSource real;
    private List<String> breeds;

    public CachingBreedSource(BreedSource real) {
        this.real = real;
    }

    @Override
    public synchronized List<String> allBreeds() {
        if (breeds == null) {
            breeds = real.allBreeds(); // slow network call, first time only
        }
        return breeds;
    }

    @Override
    public List<String> photos(String breed, int count) {
        return real.photos(breed, count); // photos are random on purpose, so never cached
    }
}
