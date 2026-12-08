package org.example.breedservice.source;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

public class CachingBreedSourceTest {
    @Test
    void allBreedsCallsTheRealSourceOnlyOnce() {
        AtomicInteger calls = new AtomicInteger();
        BreedSource real = new BreedSource() {
            public List<String> allBreeds() {
                calls.incrementAndGet();
                return List.of("beagle");
            }

            public List<String> photos(String breed, int count) {
                return List.of();
            }
        };
        CachingBreedSource cache = new CachingBreedSource(real);

        cache.allBreeds();
        List<String> second = cache.allBreeds();

        assertEquals(List.of("beagle"), second);
        assertEquals(1, calls.get());
    }

    @Test
    void photosAreFetchedFreshEveryTime() {
        AtomicInteger calls = new AtomicInteger();
        BreedSource real = new BreedSource() {
            public List<String> allBreeds() {
                return List.of();
            }

            public List<String> photos(String breed, int count) {
                calls.incrementAndGet();
                return List.of("photo.jpg");
            }
        };
        CachingBreedSource cache = new CachingBreedSource(real);

        cache.photos("beagle", 1);
        List<String> second = cache.photos("beagle", 1);

        assertEquals(List.of("photo.jpg"), second);
        assertEquals(2, calls.get());
    }
}
