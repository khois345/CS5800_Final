package org.example.breedservice.web;

import org.example.breedservice.source.BreedSource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/breeds")
public class BreedController {
    private final BreedSource breeds;

    public BreedController(BreedSource breeds) {
        this.breeds = breeds;
    }

    @GetMapping
    public List<String> breeds(@RequestParam(defaultValue = "") String search) {
        String wanted = search.toLowerCase();
        return breeds.allBreeds().stream()
                .filter(name -> name.contains(wanted))
                .toList();
    }
}
