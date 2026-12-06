# Prompts and AI-assisted instructions

Tool: Claude Code (Claude Opus 5.5) in VS Code.
Standing instructions: [CLAUDE.md](../CLAUDE.md), the course's 23 GoF patterns, how the professor wants them used, and the pattern plan for both parts.

## Part 1: coffee shop monolith

| # | Prompt (summary) | Result |
| --- | --- | --- |
| 1 | Shared CLAUDE.md and the final project spec PDF; asked for project names matching my HW repos (`CS5800_HW1`–`HW11`). | Named the projects `coffee_shop` and `dog_adoption` (snake_case folders, `org.example`). Added the root `.gitignore`. |
| 2 | "Let's set up JUnit." | Added `junit-jupiter` 5.10.2 and `junit-platform-suite` 1.10.2 to `coffee_shop/pom.xml`, same as HW11. |
| 3 | "Ok" to: build round one as a console app with the 7 patterns from CLAUDE.md, plus unit tests. | First version (before refactoring): Singleton `Menu`, Factory method `DrinkFactory`, Decorator `AddOn` (`Milk`, `ExtraShot`, `Syrup`), Builder `Order.Builder`, Strategy `PaymentStrategy`, State `OrderState`, Observer `BaristaDisplay` / `CustomerNotifier`. Console `Main`. 33 unit tests passing. |
| 4 | Asked whether the project needs TDD; wants multiple commits and TDD for safety, step by step. Start with planning: "Define the project context, requirements, use cases, architecture, UML diagrams, and the prompts." | [part1/design.md](part1/design.md): context, FR1–FR10 / NFR1–NFR4, use cases UC1–UC7 with Given/When/Then acceptance criteria, architecture, pattern table, relationships. |
| 5 | "Which UML works better, check the requirements as well" → "yeah PlantUML pls." | Chose PlantUML over Mermaid (real use case and deployment diagrams; matches HW11). Diagrams in [part1/uml/](part1/uml/): use case, architecture, class, order state, two sequence diagrams, each `.puml` + rendered `.png`. |

Render diagrams: `java -jar plantuml.jar -charset UTF-8 -tpng docs/part1/uml/*.puml` (Graphviz required).
