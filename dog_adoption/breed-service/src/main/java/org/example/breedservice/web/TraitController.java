package org.example.breedservice.web;

import org.example.breedservice.catalog.BreedCatalogFacade;
import org.example.breedservice.traits.Traits;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TraitController {
    private final BreedCatalogFacade catalog;

    public TraitController(BreedCatalogFacade catalog) {
        this.catalog = catalog;
    }

    /** Used by match-inquiry-service to score breeds for the quiz. */
    @GetMapping("/api/traits")
    public List<Traits> traits() {
        return catalog.allTraits();
    }
}
