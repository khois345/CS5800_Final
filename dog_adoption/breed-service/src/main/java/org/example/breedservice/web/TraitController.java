package org.example.breedservice.web;

import org.example.breedservice.traits.TraitCatalog;
import org.example.breedservice.traits.Traits;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TraitController {
    private final TraitCatalog traits;

    public TraitController(TraitCatalog traits) {
        this.traits = traits;
    }

    /** Used by match-inquiry-service to score breeds for the quiz. */
    @GetMapping("/api/traits")
    public List<Traits> traits() {
        return traits.all();
    }
}
