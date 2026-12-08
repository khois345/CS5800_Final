package org.example.breedservice.web;

import org.example.breedservice.catalog.BreedCatalogFacade;
import org.example.breedservice.catalog.BreedDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/breeds")
public class BreedController {
    private final BreedCatalogFacade catalog;

    public BreedController(BreedCatalogFacade catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    public List<String> breeds(@RequestParam(defaultValue = "") String search) {
        return catalog.search(search);
    }

    @GetMapping("/{name}")
    public BreedDetails breed(@PathVariable String name) {
        return catalog.details(name);
    }
}
