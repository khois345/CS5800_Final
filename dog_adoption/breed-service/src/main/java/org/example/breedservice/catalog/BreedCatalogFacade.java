package org.example.breedservice.catalog;

import org.example.breedservice.source.BreedSource;
import org.example.breedservice.source.UnknownBreedException;
import org.example.breedservice.traits.TraitCatalog;
import org.example.breedservice.traits.Traits;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Pattern: Facade.
 * Why: a breed page needs the breed list, photos and our trait data; the controllers make one call here
 * instead of knowing the breed source (Proxy over the Adapter) and the trait catalog.
 * Both parts are passed in by Spring (aggregation).
 */
@Component
public class BreedCatalogFacade {
    private static final int PHOTOS_PER_BREED = 3;

    private final BreedSource breeds;
    private final TraitCatalog traits;

    public BreedCatalogFacade(BreedSource breeds, TraitCatalog traits) {
        this.breeds = breeds;
        this.traits = traits;
    }

    /** Breed names containing the text, ignoring case; empty text returns every breed. */
    public List<String> search(String text) {
        String wanted = text.toLowerCase();
        return breeds.allBreeds().stream()
                .filter(name -> name.contains(wanted))
                .toList();
    }

    /** Photos plus trait data for one breed; throws UnknownBreedException if Dog CEO doesn't list it. */
    public BreedDetails details(String name) {
        if (!breeds.allBreeds().contains(name)) {
            throw new UnknownBreedException(name);
        }
        return new BreedDetails(name, breeds.photos(name, PHOTOS_PER_BREED), traits.find(name));
    }

    public List<Traits> allTraits() {
        return traits.all();
    }
}
