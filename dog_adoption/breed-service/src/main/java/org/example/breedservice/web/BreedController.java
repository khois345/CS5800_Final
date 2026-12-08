package org.example.breedservice.web;

import org.example.breedservice.source.BreedSource;
import org.example.breedservice.source.UnknownBreedException;
import org.example.breedservice.traits.TraitCatalog;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/breeds")
public class BreedController {
    private final BreedSource breeds;
    private final TraitCatalog traits;

    public BreedController(BreedSource breeds, TraitCatalog traits) {
        this.breeds = breeds;
        this.traits = traits;
    }

    @GetMapping
    public List<String> breeds(@RequestParam(defaultValue = "") String search) {
        String wanted = search.toLowerCase();
        return breeds.allBreeds().stream()
                .filter(name -> name.contains(wanted))
                .toList();
    }

    @GetMapping("/{name}")
    public BreedDetails breed(@PathVariable String name) {
        if (!breeds.allBreeds().contains(name)) {
            throw new UnknownBreedException(name);
        }
        return new BreedDetails(name, breeds.photos(name, 3), traits.find(name));
    }
}
