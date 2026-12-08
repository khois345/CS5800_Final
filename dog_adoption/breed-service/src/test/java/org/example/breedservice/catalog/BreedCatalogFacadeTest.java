package org.example.breedservice.catalog;

import org.example.breedservice.source.BreedSource;
import org.example.breedservice.traits.TraitCatalog;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BreedCatalogFacadeTest {
    private final BreedSource fakeSource = new BreedSource() {
        public List<String> allBreeds() {
            return List.of("beagle", "golden retriever", "labrador retriever");
        }

        public List<String> photos(String breed, int count) {
            return List.of("a.jpg", "b.jpg", "c.jpg").subList(0, count);
        }
    };
    private final BreedCatalogFacade catalog = new BreedCatalogFacade(fakeSource, new TraitCatalog());

    @Test
    void searchFindsBreedsContainingTheTextIgnoringCase() {
        assertEquals(List.of("golden retriever", "labrador retriever"), catalog.search("RET"));
    }

    @Test
    void detailsCombinesThreePhotosWithTraits() {
        BreedDetails details = catalog.details("beagle");

        assertEquals(3, details.photos().size());
        assertEquals("medium", details.traits().orElseThrow().size());
    }

    @Test
    void allTraitsComesFromTheTraitCatalog() {
        assertEquals(12, catalog.allTraits().size());
    }
}
