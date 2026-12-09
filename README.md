# CS 5800 final project

Two Java applications that apply the Gang of Four design patterns from CS 5800. Both were built test-first with Claude Code, then refactored with the tests green.

| Part | Folder | What it is | Patterns | Run with |
| --- | --- | --- | --- | --- |
| 1 | [coffee_shop](coffee_shop/) | A console app for a coffee shop counter: order drinks with add-ons, pay by cash or card, and follow each order from placed to picked up. | 8: Singleton, Factory method, Decorator, Builder, Strategy, State, Observer, Facade | IntelliJ IDEA |
| 2 | [dog_adoption](dog_adoption/) | A distributed dog adoption helper: browse breeds with photos from the Dog CEO API, take a quiz for the 3 best breeds, and send an inquiry that is confirmed by email. Three Spring Boot services communicate through REST and RabbitMQ. | 9: Adapter, Proxy, Facade, Strategy, Builder, Chain of Responsibility, Factory method, Mediator, Observer | Docker Compose |

## Getting started

- Part 1: see [coffee_shop/README.md](coffee_shop/README.md). Open the folder in IntelliJ and run `InitCoffeeShop`.
- Part 2: see [dog_adoption/README.md](dog_adoption/README.md). Run `docker compose up --build` in `dog_adoption`, then open http://localhost:8081.

Requirements: JDK 17 or newer and IntelliJ IDEA for Part 1 and the tests; Docker Desktop for Part 2.

## Docs for each part

Each project folder has the same layout:

- `docs/design.md`: context, requirements, use cases, architecture, design patterns, UML
- `docs/refactoring.md`: what was refactored (before, after, benefit) and how the code works from request to response
- `docs/prompts.md`: the prompts given to Claude Code and what each one produced
- `uml/`: PlantUML sources and rendered diagrams

## Tests

Each project (and each Part 2 service) has a `CompleteTestSuite` that runs all of its unit and acceptance tests. In IntelliJ, open it and click the green run arrow next to the class.

| Project | Tests |
| --- | --- |
| coffee_shop | 73 |
| breed-service | 19 |
| match-inquiry-service | 29 |
| notification-worker | 9 (needs Docker for a throwaway RabbitMQ) |

## AI instructions

[CLAUDE.md](CLAUDE.md) holds the standing instructions given to Claude Code: the course's 23 patterns, how the professor wants them used, and the pattern plan for both parts.
