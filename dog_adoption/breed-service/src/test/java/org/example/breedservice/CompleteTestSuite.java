package org.example.breedservice;

import org.example.breedservice.catalog.BreedCatalogFacadeTest;
import org.example.breedservice.source.CachingBreedSourceTest;
import org.example.breedservice.source.DogCeoAdapterTest;
import org.example.breedservice.traits.TraitCatalogTest;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

/** Runs every breed-service unit and acceptance test; run it before and after each refactoring step. */
@Suite
@SelectClasses({
        // Unit tests
        DogCeoAdapterTest.class,
        CachingBreedSourceTest.class,
        TraitCatalogTest.class,
        BreedCatalogFacadeTest.class,
        TraitsEndpointTest.class,
        WebPageTest.class,

        // Acceptance tests, one class per use case
        UC1BrowseBreedsAcceptanceTest.class,
        UC2ViewBreedDetailsAcceptanceTest.class
})
public class CompleteTestSuite {
}
