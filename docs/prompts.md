# Prompts and AI-assisted instructions

Tool: Claude Code (Claude Opus 5.5) in VS Code.
Standing instructions: [CLAUDE.md](../CLAUDE.md), the course's 23 GoF patterns, how the professor wants them used, and the pattern plan for both parts.

Most steps come in pairs. **Red**: empty classes plus tests that fail on purpose. **Green**: the real code, written until those tests pass.

## Part 1: coffee shop monolith

| # | Prompt (summary) | Result |
| --- | --- | --- |
| 1 | Shared CLAUDE.md and the final project spec PDF; asked for project names matching my HW repos (`CS5800_HW1`–`HW11`). | Picked the folder names `coffee_shop` and `dog_adoption`, and set up which files git ignores. |
| 2 | "Let's set up JUnit." | Added the JUnit testing library to the coffee shop project, the same version as in HW11. |
| 3 | "Ok" to: build round one as a console app with the 7 patterns from CLAUDE.md, plus unit tests. | Built a first working console app using 7 patterns: Singleton (`Menu`), Factory method (`DrinkFactory`), Decorator (`AddOn`), Builder (`Order.Builder`), Strategy (`PaymentStrategy`), State (`OrderState`) and Observer (`BaristaDisplay`, `CustomerNotifier`). 33 unit tests pass. |
| 4 | Asked whether the project needs TDD; wants multiple commits and TDD for safety, step by step. Start with planning: "Define the project context, requirements, use cases, architecture, UML diagrams, and the prompts." | Wrote the [design doc](../coffee_shop/docs/design.md): what the app is for, the requirements, 7 use cases with Given/When/Then examples, the architecture, and which pattern is used where and why. |
| 5 | "Which UML works better, check the requirements as well" → "yeah PlantUML pls." | Chose PlantUML because it can draw real use case and deployment diagrams, as in HW11. Drew 6 [diagrams](../coffee_shop/uml/): use cases, architecture, classes, order states and two step-by-step flows. |
| 6 | "We only want the barista to start when the user paid, so I don't think we need advance order status." → "yes" to: payment starts preparation automatically; cancel allowed while Preparing with a refund. | Changed the order flow: paying now sends the order straight to the barista, and cancelling while it is being made gives a refund. Updated the requirements, use cases and diagrams. |
| 7 | "Make the UML more human readable and human writing style, use my previous HWs for refs." | Redrew the diagrams in the same style as my HW5 and HW11 diagrams. |
| 8 | "Probably just actions rather than methods?" | The state and flow diagrams now describe actions in plain words ("customer pays") instead of method names. |
| 9 | "Build with TDD: base classes with failing tests, a separate commit for each use case." | Agreed on the workflow: for each use case, one commit with failing tests, then one commit with the code. Acceptance tests type into the real console like a user would. Use case 1: 5 tests fail. |
| 10 | "Do init" (rename `Main`), then "next". | Renamed the main class to `InitCoffeeShop`. Use case 1 (view the menu) works with the shared `Menu` (Singleton). 5/5 pass. |
| 11 | "Next pls" | Use case 2 (place an order), red: empty drink, drink factory, add-on and order builder classes. 17 tests fail. |
| 12 | "Next" | Use case 2, green: the factory makes drinks by name, add-ons stack their price and description (Decorator), and the builder checks the order has a name and a drink. 22/22 pass. |
| 13 | "next pls". | Use case 3 (pay), red: empty payment methods and order states. 11 tests fail. |
| 14 | "next" | Use case 3, green: pay by cash (with change), card (16 digits) or mobile. An order can only be paid once, and paying moves it to "preparing". 33/33 pass. |
| 15 | "next" | Use case 4 (barista marks the order ready, then picked up), red: empty "ready" and "picked up" states and a new console option. 6 tests fail. |
| 16 | "next" | Use case 4, green: each state knows the next one and moves the order on by itself (State), with no if/else on the status. 39/39 pass. |
| 17 | "next" | Use case 5 (cancel), red: an empty "cancelled" state and refund. 6 tests fail. |
| 18 | "next" | Use case 5, green: each state decides whether cancelling is allowed. A placed order is cancelled, a preparing order is refunded and cancelled, and a ready or picked-up order cannot be cancelled. 45/45 pass. |
| 19 | "next" | Use case 6 (get notified when ready), red: empty barista display and customer notifier. 5 tests fail. |
| 20 | "next" | Use case 6, green: the order announces every status change (Observer). The barista screen shows every change; the customer is only told when it is ready. 50/50 pass. |
| 21 | "next" | Use case 7 (list orders), red. 1 test fails. |
| 22 | "next" | Use case 7, green. All 7 use cases work: 51/51 pass (37 unit, 14 acceptance). This is the "before" version for refactoring. |
| 23 | After testing by hand: "Remove mobile option and keep asking the user until the drink is entered correctly." | Removed mobile payment, and an unknown drink name is now asked again instead of failing. Tests first. 50/50 pass. |
| 24 | "Validate the pickup time with am and pm, such as 8am or 9:30pm." | Pickup time must now look like 8am or 9:30pm, and a bad time is asked again. Tests first. 52/52 pass. |
| 25 | "Show pickup time and note in the use case 5" (console option 5, List orders). | The order list now shows the pickup time (ASAP if none) and the notes. 52/52 pass. |
| 26 | "Cash payment cancelled if not enough money, ask the user to insert more until enough." | If the cash is short, the app asks "Insert $X more" until the total is covered. 53/53 pass. |
| 27 | "Update the card number validation, such as entering 1111 1111 1111 1111, and repeat asking until correctly entered." | A card number must have 16 digits, spaces are allowed, and a wrong number is asked again. 53/53 pass. |
| 28 | "For failed or error user input, keep repeating until the user enters correctly." | Added 5 tests for bad input (blank name, y/n answer, payment method, cash amount, order number), then made every question repeat until the answer is valid, using one shared helper. 58/58 pass. |
| 29 | "Let's do refactor. However, we will need a complete test suite file before refactoring to make sure everything is still functional." | Added `CompleteTestSuite`, which runs every unit and acceptance test in one go, like HW11. It is run before and after every refactoring step. 58/58 pass. |
| 30 | "next" | Refactor 1, red: an empty `CoffeeShopFacade` (Facade) and 10 tests for it. Only those 10 fail. |
| 31 | "next" | Refactor 1, green: the facade now does the shop work (making drinks, placing, finding and cancelling orders), and the console only asks questions and prints answers. Started [refactoring.md](../coffee_shop/docs/refactoring.md). 68/68 pass. |
| 32 | "Refactor base class" | Refactor 2, red: an empty shared parent class `BaseDrink` and 3 tests. Only those 3 fail. |
| 33 | "next" | Refactor 2, green: the four drinks had copy-pasted code; now `BaseDrink` holds it once and each drink is one line (no repetition). 71/71 pass. |
| 34 | "Update the diagram and design." | Updated the diagrams and design doc to show the Facade (the 8th pattern) and `BaseDrink`, and simplified the diagrams so they are easier to read. |
| 35 | "Fix the cash bug." | Paying the exact amount in cash could fail, because 3.10 + 3.70 comes out as 6.800000000000001 in a computer. Money is now compared in whole cents. Test first. 72/72 pass. |
| 36 | "Add the request to response walkthrough and README." | Added a step-by-step walk-through of one order through the code to refactoring.md, and a README on how to run the app and tests in IntelliJ. |

## Part 2: dog adoption helper (distributed)

| # | Prompt (summary) | Result |
| --- | --- | --- |
| 1 | "Let's move on to Part 2." Chose a small web page, creating the projects myself in IntelliJ, and a log plus fake inbox for notifications. | Settings for three Spring Boot projects: `breed-service` (web), `match-inquiry-service` (web and RabbitMQ) and `notification-worker` (RabbitMQ and email). |
| 2 | "Start the Part 2 docs." | Wrote the [design doc](../dog_adoption/docs/design.md): what the app is for, requirements, 5 use cases, what each service does and which data it owns, how messages flow, the REST API, why this architecture, and 7 patterns (Adapter, Proxy, Strategy, Builder, Factory method, Mediator, Observer), with Facade and Chain of Responsibility planned for refactoring. Drew the [diagrams](../dog_adoption/uml/), including one class diagram per service. |
| 3 | "Let's start with the first use case." | Use case 1 (browse breeds), red: an empty `DogCeoAdapter` (Adapter, converts the Dog CEO API's data to ours), `CachingBreedSource` (Proxy, remembers the breed list) and breed list endpoint. Tests use a small fake Dog CEO server, so they never call the real website. 7 tests fail. |
| 4 | "next" | Use case 1, green: the breed list comes from Dog CEO, is sorted, searchable, and kept after the first call. If Dog CEO is down, the API answers 503 with a clear message. 8/8 pass, and it works with the real Dog CEO API. |
| 5 | "next" | Use case 2 (breed details), red: empty photo lookup, breed trait data and details endpoint. 6 tests fail. |
| 6 | "next" | Use case 2, green: a breed shows 3 random photos plus our own trait data (size, energy, good with kids, apartment friendly) for 12 breeds; an unknown breed answers 404. 14/14 pass, and it works with the real Dog CEO API. |
| 7 | "Can you implement the complete test suite first." | Added a `CompleteTestSuite` to breed-service that runs all its tests in one go. 13/13 pass. |
| 8 | "next" | Use case 3 (quiz), red: breed-service shares its trait data, and match-inquiry-service gets empty scoring rules (Strategy). 11 tests fail. |
| 9 | "next" | Use case 3, green: three scoring rules (apartment living, active owner, family with kids); the "what matters most" answer picks the rule, and the best 3 breeds come back with a reason. A bad answer gets a clear error. All tests pass (15 and 9), and it works with both services running together. |
| 10 | "next" | Use case 4 (send an inquiry), red: an empty inquiry builder (Builder), inquiry storage and message sender for RabbitMQ (faked in tests). 10 tests fail. |
| 11 | "next pls" | Use case 4, green: an inquiry is checked (name, email format, breed exists), given the next id, kept in memory, and sent to RabbitMQ as JSON on the `inquiries` fanout exchange; the page gets 201 with the id straight away, and the inquiry can be fetched by id. The checks are a plain if/else chain for now, to be refactored later. 19/19 pass. |
| 12 | "next pls" | Use case 5 (get notified), red, in notification-worker: an empty `NotifierFactory` (Factory method) that will pick an email or log notifier, two listeners that each get their own copy of every inquiry from their own queue (Observer), and the queue setup. The acceptance tests start a throwaway RabbitMQ in Docker (Testcontainers), as CLAUDE.md suggests. 5 unit tests fail; the 4 acceptance tests need Docker running. |
| 13 | "Yeah lets use docker then" | Use case 5, green: the factory picks an email or log notifier from the buyer's choice; the notify listener sends the email (to the Mailpit test inbox) or writes a log line; the audit listener writes an audit line for every inquiry; a message that keeps failing is dropped instead of retried forever. 9/9 pass with a real RabbitMQ in Docker. Checked the whole system end to end: two inquiries through the REST API, one email in Mailpit, audit and log lines in the worker. |
| 14 | "next pls" | Added `docker-compose.yml` and a Dockerfile per service, so one command (`docker compose up --build`) starts RabbitMQ, the Mailpit test inbox and all three services; Maven builds each service inside Docker, so nothing else needs installing. Checked in Docker: breeds from the real Dog CEO API, the quiz across containers, an inquiry ending as an email in Mailpit, and an email sent while the worker was stopped arriving after it restarted. |
| 15 | "next pls" | Added the web page, served by breed-service at http://localhost:8081: search breeds and see photos and traits, take the quiz for a top 3, and send an inquiry (a button on a breed or a match fills in the breed). match-inquiry-service now allows the page's address (CORS), so the browser may call it from another port. Tests first: a page test and a CORS test failed, then passed (16 and 20). Checked in Docker: the page loads, the quiz and an inquiry work from the page's address, and the email reaches Mailpit. |
| 16 | "hmm can we add more options for the quiz?" | The quiz now asks for medium activity as well as low and high, and for a preferred size (small, medium, large or any). "The right size" is a new "what matters most" choice with its own scoring rule, `RightSize` (one more Strategy class); the other rules give a small bonus when the size fits. Updated the page, the design doc and the class diagram. Tests first: a new scoring rule test and a quiz acceptance case. 22/22 pass, and it works in Docker. |
| 17 | "next pls" | Refactoring 1, Facade: `BreedCatalogFacade` in breed-service now does breed search, breed details (photos plus traits) and the trait list, so the two controllers only pass requests to it. Tests first: 3 facade tests failed, then all 19 passed with the acceptance tests unchanged. Started the Part 2 [refactoring notes](../dog_adoption/docs/refactoring.md) and updated the design doc and class diagram. |
| 18 | "next pls" | Refactoring 2, Chain of Responsibility: the inquiry checks moved out of the controller's if/else chain into four linked checks (required fields, email format, contact method, breed exists), with the call to breed-service last. Also fixed a gap: an unknown contact method is now rejected with 400 instead of being accepted. Tests first: 5 check tests and a new acceptance case failed, then all 28 passed. Updated the refactoring notes, the design doc and the diagrams. |
| 19 | "next" | Added a request-to-response walkthrough to the Part 2 refactoring notes (browse, quiz, inquiry and email, step by step, naming the pattern at each step) and a Part 2 README: what each service does, how to start everything with Docker, the addresses to open, how to show the queue holding messages while the worker is stopped, and how to run the tests. |

Render diagrams: `java -jar plantuml.jar -charset UTF-8 -tpng coffee_shop/uml/*.puml dog_adoption/uml/*.puml` (Graphviz required).
