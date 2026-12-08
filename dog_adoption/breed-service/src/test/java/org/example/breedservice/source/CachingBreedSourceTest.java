package org.example.breedservice.source;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class CachingBreedSourceTest {
    @Test
    void allBreedsCallsTheRealSourceOnlyOnce() {
        AtomicInteger calls = new AtomicInteger();
        BreedSource real = () -> {
            calls.incrementAndGet();
            return List.of("beagle");
        };
        CachingBreedSource cache = new CachingBreedSource(real);

        cache.allBreeds();
        List<String> second = cache.allBreeds();

        assertEquals(List.of("beagle"), second);
        assertEquals(1, calls.get());
    }
}
