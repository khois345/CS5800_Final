# Part 2: Refactoring summary

Each refactoring was done test first: new tests were written and added to the service's `CompleteTestSuite` (red), then the code was changed until the whole suite passed (green). The acceptance tests did not change, which shows the services behave the same from the outside.

| # | Before | After | Benefit |
| --- | --- | --- | --- |
| 1 | `BreedController` knew the breed source and the trait catalog: it filtered the breed list for search, checked that a breed exists, fetched 3 photos and looked up traits itself. `TraitController` held the trait catalog too. | `BreedCatalogFacade` (Facade, in the new `catalog` package) offers `search`, `details` and `allTraits`. Both controllers hold only the facade, and each endpoint is one line. `BreedDetails` moved to `catalog`, next to the class that builds it. | Single responsibility: the controllers only map HTTP to calls, and the breed logic can be tested without starting the web server (`BreedCatalogFacadeTest`, 3 tests). A change in how breeds are combined (for example more photos) is one place, not every controller. |
| 2 | `InquiryController.create()` started with an if/else chain: buyer name, then email format, then breed exists (a call to breed-service). The contact method was not checked at all, so "pigeon" got 201 and the worker later dropped the message. | `InquiryCheck` (Chain of Responsibility, abstract class) with `RequiredFields` → `EmailFormat` → `KnownContactMethod` → `BreedExists`. Each check rejects the inquiry with a 400 reason or passes it on. `InquiryCheckConfig` links them in order, and the controller makes one call, `checks.check(request)`. | Open/closed: a new rule is one new class plus one line in `InquiryCheckConfig`; the controller and the other checks don't change. The order is visible in one place, and the network call stays last so bad input never reaches breed-service. Fixed the missing contact-method check (new UC4 case). Each check has its own unit test (`InquiryCheckTest`, 5 tests). |

## How the final code works: request to response

Example: Ana searches for a retriever, takes the quiz, and sends an inquiry about the golden retriever, asking to be confirmed by email.

**Browsing breeds (breed-service, synchronous REST)**

1. The web page (served by breed-service at `http://localhost:8081`) calls `GET /api/breeds?search=retriever`. `BreedController` passes the text to `BreedCatalogFacade.search()` (Facade).
2. The facade asks its `BreedSource` for every breed. That source is `CachingBreedSource` (Proxy): on the first call it asks the real source and keeps the list; every later call returns the kept list without touching the network.
3. The real source is `DogCeoAdapter` (Adapter). It calls Dog CEO's `/breeds/list/all`, which answers `{"message": {"retriever": ["golden", ...]}, "status": "success"}`, and converts it into our sorted names such as "golden retriever". The facade keeps the names containing "retriever" and the page lists them.
4. Ana clicks "golden retriever": `GET /api/breeds/golden retriever` → `BreedCatalogFacade.details()`. It checks the name is in the cached list (otherwise 404), asks the adapter for 3 photos (the adapter turns the name into Dog CEO's path `retriever/golden`), and adds our trait data from `TraitCatalog`. The page shows the photos and traits.

**Taking the quiz (match-inquiry-service, synchronous REST between services)**

5. The page posts Ana's answers to `POST http://localhost:8082/api/matches`, for example house, high activity, kids, large, and "kids" matters most. `MatchController` asks `BreedClient` for `GET /api/traits` from breed-service. This service-to-service call is synchronous, because the quiz can't be scored without the data.
6. `Matcher.topThree()` checks the answers (400 names a bad one), then picks the scoring rule from "what matters most": `FamilyWithKids` (Strategy). It scores every breed, sorts by score and returns the best 3 with a reason, such as "good with kids, high energy like you, large like you wanted".

**Sending the inquiry (match-inquiry-service → RabbitMQ)**

7. Ana clicks "Ask" on the golden retriever and sends the form: `POST /api/inquiries`. `InquiryController` calls `checks.check(request)`, the first link of the chain (Chain of Responsibility): `RequiredFields` → `EmailFormat` → `KnownContactMethod` → `BreedExists`. Each check either answers 400 with a reason or passes the request on; `BreedExists` asks breed-service last, so bad input never costs a network call.
8. The controller builds the inquiry with `Inquiry.builder()...build()` (Builder; the contact method defaults to email), `InquiryStore` gives it id 1 and keeps it, and `InquiryPublisher` sends it as JSON to the `inquiries` fanout exchange on RabbitMQ.
9. The controller answers `201 {"id": 1, "status": "SENT"}` straight away. It does not wait for the email and does not know the worker exists: RabbitMQ sits between them (Mediator). The page shows "Inquiry #1 sent."

**Getting notified (notification-worker, asynchronous)**

10. The fanout exchange copies the message into both queues bound to it, `inquiry.notify` and `inquiry.audit` (Observer: each listener subscribes with its own queue, and a new subscriber needs no change to the publisher). If the worker is stopped, the messages wait in the durable queues and are delivered when it starts again.
11. `NotifyListener` receives its copy and asks `NotifierFactory.create("email")` (Factory method) for a notifier. It gets an `EmailNotifier`, which sends "Your inquiry #1 about the golden retriever" through Mailpit (`http://localhost:8025`). For "log" it would get a `LogNotifier` that only writes a line.
12. `AuditListener` receives its own copy and writes `[AUDIT] Inquiry #1: Ana (ana@example.com) about golden retriever`.

The page talks to the two services only through REST; match-inquiry-service talks to breed-service through REST and to the worker only through RabbitMQ.
