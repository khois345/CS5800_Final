# Coffee shop ordering (Part 1)

A console app for a coffee shop counter: customers order drinks with add-ons, pay by cash or card, and the barista moves orders through Preparing, Ready and Picked up.

## Requirements

- IntelliJ IDEA (Maven is built in)
- JDK 20 or newer

## Run the app

1. In IntelliJ, open the `coffee_shop` folder. It loads as a Maven project.
2. Open `src/main/java/InitCoffeeShop.java` and click the green run arrow next to `main`.
3. Type in the Run window.

Menu options: 1 view menu, 2 place order, 3 mark ready / picked up, 4 cancel, 5 list orders, 0 exit.

## Run the tests

Open `src/test/java/CompleteTestSuite.java` and click the green run arrow next to the class. It runs every unit and acceptance test.

## Docs

- [docs/design.md](docs/design.md): context, requirements, use cases, architecture, design patterns, UML
- [docs/refactoring.md](docs/refactoring.md): refactoring summary and how the code works from request to response
- [uml/](uml/): PlantUML sources and rendered diagrams
- [../docs/prompts.md](../docs/prompts.md): prompts used with Claude Code
