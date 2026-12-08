# Part 2: Refactoring summary

Each refactoring was done test first: new tests were written and added to the service's `CompleteTestSuite` (red), then the code was changed until the whole suite passed (green). The acceptance tests did not change, which shows the services behave the same from the outside.

| # | Before | After | Benefit |
| --- | --- | --- | --- |
| 1 | `BreedController` knew the breed source and the trait catalog: it filtered the breed list for search, checked that a breed exists, fetched 3 photos and looked up traits itself. `TraitController` held the trait catalog too. | `BreedCatalogFacade` (Facade, in the new `catalog` package) offers `search`, `details` and `allTraits`. Both controllers hold only the facade, and each endpoint is one line. `BreedDetails` moved to `catalog`, next to the class that builds it. | Single responsibility: the controllers only map HTTP to calls, and the breed logic can be tested without starting the web server (`BreedCatalogFacadeTest`, 3 tests). A change in how breeds are combined (for example more photos) is one place, not every controller. |
