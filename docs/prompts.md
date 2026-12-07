# Prompts and AI-assisted instructions

Tool: Claude Code (Claude Opus 5.5) in VS Code.
Standing instructions: [CLAUDE.md](../CLAUDE.md), the course's 23 GoF patterns, how the professor wants them used, and the pattern plan for both parts.

## Part 1: coffee shop monolith

| # | Prompt (summary) | Result |
| --- | --- | --- |
| 1 | Shared CLAUDE.md and the final project spec PDF; asked for project names matching my HW repos (`CS5800_HW1`–`HW11`). | Named the projects `coffee_shop` and `dog_adoption` (snake_case folders, `org.example`). Added the root `.gitignore`. |
| 2 | "Let's set up JUnit." | Added `junit-jupiter` 5.10.2 and `junit-platform-suite` 1.10.2 to `coffee_shop/pom.xml`, same as HW11. |
| 3 | "Ok" to: build round one as a console app with the 7 patterns from CLAUDE.md, plus unit tests. | First version (before refactoring): Singleton `Menu`, Factory method `DrinkFactory`, Decorator `AddOn` (`Milk`, `ExtraShot`, `Syrup`), Builder `Order.Builder`, Strategy `PaymentStrategy`, State `OrderState`, Observer `BaristaDisplay` / `CustomerNotifier`. Console `Main`. 33 unit tests passing. |
| 4 | Asked whether the project needs TDD; wants multiple commits and TDD for safety, step by step. Start with planning: "Define the project context, requirements, use cases, architecture, UML diagrams, and the prompts." | [coffee_shop/docs/design.md](../coffee_shop/docs/design.md): context, FR1–FR10 / NFR1–NFR4, use cases UC1–UC7 with Given/When/Then acceptance criteria, architecture, pattern table, relationships. |
| 5 | "Which UML works better, check the requirements as well" → "yeah PlantUML pls." | Chose PlantUML over Mermaid (real use case and deployment diagrams; matches HW11). Diagrams in [coffee_shop/uml/](../coffee_shop/uml/): use case, architecture, class, order state, two sequence diagrams, each `.puml` + rendered `.png`. |
| 6 | "We only want the barista to start when the user paid, so I don't think we need advance order status." → "yes" to: payment starts preparation automatically; cancel allowed while Preparing with a refund. | FR7/FR8, UC3–UC5 rewritten; UC4 is now "Mark order ready / picked up" (barista). Updated use case, state, class and both sequence diagrams. |
| 7 | "Make the UML more human readable and human writing style, use my previous HWs for refs." | Rewrote all six diagrams in the HW5/HW11 style: `title X - Y`, fields `--` constructor `..` methods, `' Comment` section labels, `"many"` multiplicity, no stereotypes. PascalCase file names. Pattern names shown in package titles. |
| 8 | "Probably just actions rather than methods?" | State and sequence diagrams now use plain actions ("customer pays", "barista marks ready"). Class diagram keeps method signatures. |
| 9 | "Build with TDD: base classes with failing tests, a separate commit for each use case." | One red commit (skeletons that throw "Not implemented yet" + unit and acceptance tests) and one green commit (implementation) per use case. Acceptance tests drive the real console through `ConsoleRunner`. UC1 red: 5 tests failing. |
| 10 | "Do init" (rename `Main`), then "next". | Renamed the entry class to `InitCoffeeShop` (HW11 used `initVendingMachine`). UC1 green: implemented `Menu` (Singleton) and the console's "View menu" option. 5/5 tests pass. |
| 11 | "Next pls" | UC2 red: skeletons for drinks, `DrinkFactory`, add-on decorators and a trimmed `Order` (builder, getters, total only; payment/state/listeners come with UC3–UC6). Unit tests for factory, add-ons, builder + 3 acceptance tests. 17 new tests failing, UC1 still green. |
| 12 | "Next" | UC2 green: drinks read their price from `Menu`, `DrinkFactory` switch, add-on decorators stack cost and description, `Order.Builder` validates name and at least one drink. Console "Place order" flow; errors print instead of crashing. 22/22 tests pass. |
| 13 | "next pls". | UC3 red: `PaymentStrategy` + `CashPayment`, `CardPayment`, `MobilePayment` skeletons; `OrderState` with `Placed`, `Preparing`; `Order.checkout()`. `PaymentStrategyTest`, first two `OrderStateTest` tests, 3 acceptance tests; UC2 acceptance input now pays cash. 11 new tests failing, UC1–UC2 still green. |
| 14 | "next" | UC3 green: cash (change), card (16 digits) and mobile (wallet id) payments; `Order.checkout()` pays once and a successful payment moves `Placed` → `Preparing`. Console asks for the payment method and keeps only paid orders. 33/33 tests pass. |
| 15 | "next" | UC4 red: `Ready`, `PickedUp` skeletons, `Order.next()`, console option "3) Mark order ready / picked up". 3 `OrderStateTest` tests + 3 acceptance tests; `ConsoleRunner.nextOrderId()` so tests know the order number. 6 new tests failing, UC1–UC3 still green. |
| 16 | "next" | UC4 green: `Preparing` → `Ready` → `PickedUp`, each state switching the order itself; `PickedUp` refuses to move on. `Order.next()` delegates to the current state. Console finds the order by number and prints its new status. 39/39 tests pass. |
| 17 | "next" | UC5 red: `cancel()` added to `OrderState` (skeleton in every state), new `Cancelled` state, `Order.cancel()` / `refund()` / `isRefunded()`, console option "4) Cancel order". 4 `OrderStateTest` tests + 2 acceptance tests. 6 new tests failing, UC1–UC4 still green. |
| 18 | "next" | UC5 green: each state answers `cancel()` itself (`Placed` cancels, `Preparing` refunds and cancels, `Ready` / `PickedUp` / `Cancelled` refuse). Console cancels by order number and shows the refund. 45/45 tests pass; no "Not implemented yet" left. |
| 19 | "next" | UC6 red: `BaristaDisplay`, `CustomerNotifier` skeletons, `Order.addListener()` / `removeListener()` skeletons. `OrderObserverTest` (4) + 1 acceptance test. Console left unchanged so UC2–UC5 stay green. 5 new tests failing. |
| 20 | "next" | UC6 green: `Order` holds a `PropertyChangeSupport` and fires `status` on every state change; `BaristaDisplay` prints every change, `CustomerNotifier` only READY. Console subscribes both before checkout. 50/50 tests pass. |
| 21 | "next" | UC7 red: console option "5) List orders" stub + 1 acceptance test (two orders listed with customer, status, total, items). No new domain methods, so no new unit tests. 1 new test failing, UC1–UC6 still green. |
| 22 | "next" | UC7 green: console lists every order with number, customer, status, total and items. All 7 use cases done: 51/51 tests pass (37 unit, 14 acceptance). This is the "before" version for refactoring. |

Render diagrams: `java -jar plantuml.jar -charset UTF-8 -tpng coffee_shop/uml/*.puml` (Graphviz required).
