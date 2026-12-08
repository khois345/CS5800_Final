package org.example.breedservice.traits;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TraitCatalogTest {
    private final TraitCatalog catalog = new TraitCatalog();

    @Test
    void findReturnsTraitsForAKnownBreedOnly() {
        Traits beagle = catalog.find("beagle").orElseThrow();

        assertEquals("beagle", beagle.breed());
        assertTrue(beagle.goodWithKids());
        assertTrue(catalog.find("affenpinscher").isEmpty());
    }
}
