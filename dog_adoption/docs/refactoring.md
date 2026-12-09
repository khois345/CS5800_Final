# Part 2: Refactoring

How each refactor was done: write new tests and add them to the service's `CompleteTestSuite` (red), then change the code until the whole suite passes (green). The acceptance tests didn't change, so the API behaves the same from outside.

## Refactor 1: Facade (breed-service)

| | |
| --- | --- |
| **Before** | `BreedController` did the breed work itself: filtered the list for search, checked the breed exists, fetched 3 photos, looked up traits. `TraitController` also held the trait catalog. |
| **After** | `BreedCatalogFacade` offers `search`, `details` and `allTraits`. Both controllers hold only the facade, and each endpoint is one line. |
| **Benefit** | Single responsibility: controllers only map HTTP. The breed logic is tested without a web server (`BreedCatalogFacadeTest`, 3 tests), and a change like "more photos" is in one place. |

## Refactor 2: Chain of Responsibility (match-inquiry-service)

| | |
| --- | --- |
| **Before** | `InquiryController.create()` started with an if/else chain: name, email, breed exists. The contact method wasn't checked, so "pigeon" got 201 and the worker later dropped the message. |
| **After** | Abstract `InquiryCheck` with `RequiredFields` → `EmailFormat` → `KnownContactMethod` → `BreedExists`. Each rejects with a 400 reason or passes on. `InquiryCheckConfig` links them; the controller calls `checks.check(request)`. |
| **Benefit** | Open/closed: a new rule is one class plus one line in the config. The order is visible in one place, and the network call runs last. Fixed the contact-method gap (new UC4 case). 5 new unit tests in `InquiryCheckTest`. |

## How the final code works: request to response

Example: Ana searches for a retriever, takes the quiz, and sends an inquiry about the golden retriever, asking for an email.

**1. Browse breeds** (breed-service, REST)

| Step | What happens | Pattern |
| --- | --- | --- |
| 1 | The page calls `GET /api/breeds?search=retriever`. `BreedController` calls `BreedCatalogFacade.search()`. | Facade |
| 2 | The facade asks `CachingBreedSource` for all breeds. First call: it asks the real source and keeps the list. Later calls: no network. | Proxy |
| 3 | The real source, `DogCeoAdapter`, calls Dog CEO's `/breeds/list/all` (`{"message": {"retriever": ["golden", ...]}, ...}`) and returns our sorted names, like "golden retriever". | Adapter |
| 4 | Ana clicks golden retriever: `details()` checks the name (else 404), gets 3 photos (the adapter turns the name into the path `retriever/golden`), and adds traits from `TraitCatalog`. | Facade, Adapter |

**2. Take the quiz** (match-inquiry-service, REST between services)

| Step | What happens | Pattern |
| --- | --- | --- |
| 5 | The page posts the answers to `POST /api/matches` (house, high, kids, large, kids matters most). `BreedClient` fetches `GET /api/traits` from breed-service. This call is synchronous because the quiz needs the data now. | |
| 6 | `Matcher.topThree()` checks the answers (bad one → 400), picks `FamilyWithKids` from "what matters most", scores every breed, and returns the best 3 with reasons. | Strategy |

**3. Send the inquiry** (match-inquiry-service → RabbitMQ)

| Step | What happens | Pattern |
| --- | --- | --- |
| 7 | `POST /api/inquiries` → `checks.check(request)`: required fields → email → contact method → breed exists. The first failure answers 400; `BreedExists` calls breed-service last. | Chain of Responsibility |
| 8 | `Inquiry.builder()...build()` makes the inquiry (contact defaults to email), `InquiryStore` gives it id 1, and `InquiryPublisher` sends it as JSON to the `inquiries` exchange. | Builder |
| 9 | The controller returns `201 {"id": 1, "status": "SENT"}` at once. It never waits for the email or knows the worker exists. | Mediator |

**4. Get notified** (notification-worker, async)

| Step | What happens | Pattern |
| --- | --- | --- |
| 10 | The fanout exchange copies the message into `inquiry.notify` and `inquiry.audit`. If the worker is down, the messages wait in the queues. | Observer |
| 11 | `NotifyListener` asks `NotifierFactory.create("email")` and gets an `EmailNotifier`, which sends "Your inquiry #1 about the golden retriever" to Mailpit. "log" would give a `LogNotifier`. | Factory method |
| 12 | `AuditListener` writes `[AUDIT] Inquiry #1: Ana (ana@example.com) about golden retriever`. | Observer |

In short: the page uses REST; match-inquiry-service uses REST to reach breed-service and only RabbitMQ to reach the worker.
