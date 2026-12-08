# Part 2: Dog Buying and Adoption Helper (Distributed)

## 1. Context

People who want a dog often pick a breed by looks alone and later find it doesn't fit their home: too big for an apartment, too energetic for a quiet owner, not good with small children. Breeders and shelters then get vague emails with no breed or contact details.

This application helps a future owner choose a breed and contact a breeder about it. They browse breeds with real photos, take a short quiz that ranks breeds for their situation, and send an inquiry about a breed. The inquiry is confirmed by email without making the person wait for the email to be sent.

It is a distributed system: three small Spring Boot services and a RabbitMQ message broker, started together with Docker Compose. Breed names and photos come from the open public Dog CEO API (`https://dog.ceo/api`).

Out of scope: user accounts, payments, a real breeder directory, real email delivery (emails go to a local test inbox), breed detection from photos.

## 2. Requirements

### Functional

| ID | Requirement |
| --- | --- |
| FR1 | List all dog breeds from the Dog CEO API, sorted by name, with a search by name. |
| FR2 | Show one breed's details: up to 3 random photos from Dog CEO, plus our trait data (size, energy, good with kids, apartment friendly) when we have it. An unknown breed returns 404. |
| FR3 | Breed names and photos are cached after the first call, so repeat requests don't call Dog CEO again. |
| FR4 | Quiz: the person answers home type (apartment or house), activity level (low, medium or high), whether they have young kids, preferred size (small, medium, large or any), and what matters most (apartment living, activity, kids, or size). The answers return the top 3 breeds with a score and a short reason. |
| FR5 | The "what matters most" answer picks the matching rule used to score breeds. |
| FR6 | Send an inquiry about a breed with buyer name, email, how to be contacted (email or log only), and an optional phone and message. Name, email and an existing breed are required; the email must look like an email; the contact method, if given, must be email or log. Invalid inquiries return 400 with the reason. |
| FR7 | A valid inquiry is stored, gets an id, returns 201 at once, and is published to the message broker. It can be looked up by id. |
| FR8 | The notification worker receives every inquiry and contacts the buyer the way they asked: an email to the test inbox, or a log line. |
| FR9 | Every inquiry is also written to an audit log by a second, independent subscriber. |
| FR10 | If the notification worker is down, inquiries are still accepted and are delivered when it comes back. |

### Non-functional

| ID | Requirement |
| --- | --- |
| NFR1 | Java 17 language level (built with JDK 20), Spring Boot 4, Maven, one Docker Compose file starts everything. |
| NFR2 | Services talk only through REST (synchronous) or RabbitMQ (asynchronous); no shared database or shared code. |
| NFR3 | Every requirement has an automated test. Unit tests mock Dog CEO and RabbitMQ; acceptance tests are Given/When/Then, one class per use case. |
| NFR4 | If Dog CEO is unreachable the API returns 503 with a clear message, never a stack trace. |
| NFR5 | Adding a new matching rule, notifier or subscriber changes one class plus one registration, not the existing callers. |

## 3. Use cases

Actors: **Future owner** (uses the web page), **Breeder** (receives inquiries, through the audit log in this version), **Dog CEO API** (external system).

![Use case diagram](../uml/UseCase.png)

Source: [../uml/UseCase.puml](../uml/UseCase.puml)

Each use case's acceptance criteria are written as Given/When/Then; each becomes one acceptance test.

**UC1 Browse breeds** (FR1, FR3)
- Main flow: open the page → see all breeds → type part of a name to filter.
- Given Dog CEO returns its breed list, when the owner opens the breed list, then all breeds are shown sorted by name.
- Given Dog CEO returns its breed list, when the owner searches for "RET", then only breeds containing it are shown, ignoring case.
- Given the breed list was loaded once, when it is requested again, then Dog CEO is not called a second time.
- Given Dog CEO is unreachable or failing, when the owner opens the breed list, then the API returns 503 with "Breed data is unavailable, try again later".

**UC2 View breed details** (FR2, FR3)
- Main flow: pick a breed → see photos and traits.
- Given a breed we have traits for (such as beagle), when its details are requested, then up to 3 photos and its traits are returned.
- Given a breed with no trait data, when its details are requested, then photos are returned and traits are marked unknown.
- Given an unknown breed name, when its details are requested, then 404 "Unknown breed: X" is returned.

**UC3 Take the quiz** (FR4, FR5)
- Main flow: answer four questions → see the top 3 breeds with scores and reasons → open one (UC2) or send an inquiry (UC4).
- Given an apartment, low activity, no kids, and "apartment living" matters most, when the quiz is submitted, then 3 breeds are returned, best first, and the top one is apartment friendly.
- Given a house, high activity, and "activity" matters most, when the quiz is submitted, then the top breed has high energy.
- Given a house, medium activity, small dogs preferred, and "size" matters most, when the quiz is submitted, then the top breed is small with medium energy.
- Given young kids and "kids" matters most, when the quiz is submitted, then every returned breed is good with kids.
- Given a missing or unknown answer, when the quiz is submitted, then 400 names the bad answer.

**UC4 Send an inquiry** (FR6, FR7)
- Main flow: from a breed, fill in name, email, contact method, optional phone and message → submit → see "Inquiry #id sent".
- Given a valid inquiry for beagle, when it is submitted, then 201 is returned with an id, and the inquiry can be fetched by that id.
- Given a missing name, when it is submitted, then 400 "Buyer name is required".
- Given the email "ana-at-mail", when it is submitted, then 400 "Email must look like name@example.com".
- Given a breed that doesn't exist, when it is submitted, then 400 "Unknown breed: X".
- Given the contact method "pigeon", when it is submitted, then 400 "Contact method must be email or log".
- Given an inquiry id that doesn't exist, when it is fetched, then 404 is returned.

**UC5 Get notified** (FR8, FR9, FR10)
- Main flow: an inquiry is published → the worker contacts the buyer → the audit log records it.
- Given an inquiry that asks for email, when it is published, then an email to the buyer arrives in the test inbox with the breed in the subject.
- Given an inquiry that asks for log only, when it is published, then the worker logs it and sends no email.
- Given any inquiry, when it is published, then the audit subscriber records it as well.
- Given the worker is stopped, when an inquiry is submitted, then it is still accepted (201), and the email arrives after the worker starts.

## 4. Architecture

Three services, one message broker, one external API, and a test mail server, each in its own Docker container.

![Deployment and message flow](../uml/Deployment.png)

Source: [../uml/Deployment.puml](../uml/Deployment.puml)

### Service boundaries and data responsibilities

| Service | Port | Responsibility | Data it owns |
| --- | --- | --- | --- |
| `breed-service` | 8081 | Our breed REST API and the web page. Wraps the Dog CEO API. | Trait data for the breeds we know; the cache of Dog CEO breed names. |
| `match-inquiry-service` | 8082 | Quiz matching and inquiries. Publishes each new inquiry. | Inquiries (in memory, by id). |
| `notification-worker` | none | Listens for inquiries and contacts buyers; writes the audit log. | Nothing stored; emails go to Mailpit, audit lines to its log. |
| RabbitMQ | 5672, 15672 | Fanout exchange `inquiries` with one queue per subscriber. | Messages waiting to be delivered (durable queues). |
| Mailpit | 1025, 8025 | Test mail server with a web inbox. | Received test emails. |
| Dog CEO API | external | Breed names and photo URLs. | Owned by Dog CEO; we only read it. |

### Communication flow

1. **Browser → breed-service (REST, synchronous):** `GET /api/breeds`, `GET /api/breeds/{name}`. breed-service calls Dog CEO the first time and caches the breed list.
2. **Browser → match-inquiry-service (REST, synchronous):** `POST /api/matches`, `POST /api/inquiries`, `GET /api/inquiries/{id}`.
3. **match-inquiry-service → breed-service (REST, synchronous):** `GET /api/traits` to score breeds, and `GET /api/breeds` to check that an inquiry's breed exists.
4. **match-inquiry-service → RabbitMQ (asynchronous):** publishes `inquiry.created` to the `inquiries` fanout exchange and returns 201 straight away.
5. **RabbitMQ → notification-worker (asynchronous, publish-subscribe):** two queues are bound to the exchange, `inquiry.notify` and `inquiry.audit`; each gets its own copy of every inquiry.
6. **notification-worker → Mailpit (SMTP):** sends the confirmation email.

### REST API

| Service | Method and path | Success | Errors |
| --- | --- | --- | --- |
| breed-service | `GET /api/breeds?search=bea` | 200, list of breed names | 503 Dog CEO down |
| breed-service | `GET /api/breeds/{name}` | 200, `{name, photos, traits}` | 404 unknown breed, 503 |
| breed-service | `GET /api/traits` | 200, list of `{breed, size, energy, goodWithKids, apartmentFriendly}` | none |
| match-inquiry-service | `POST /api/matches` | 200, top 3 `{breed, score, reason}` | 400 bad answer |
| match-inquiry-service | `POST /api/inquiries` | 201, `{id, status}` | 400 invalid inquiry |
| match-inquiry-service | `GET /api/inquiries/{id}` | 200, the inquiry | 404 |

### Why this architecture

- **Separate services** match separate reasons to change: breed data depends on a third-party API, matching rules change with product ideas, and notification channels change with operations. Each can be deployed and scaled on its own.
- **REST for questions that need an answer now** (breeds, matches, "was my inquiry accepted?"). This is tight coupling, so it is kept to calls where the caller cannot continue without the answer.
- **A message broker for work that can happen later** (sending email). The inquiry service never waits for, or even knows about, the worker; if the worker is down the message waits in a durable queue. This is the reliability vs. performance trade-off: the buyer gets a fast 201, and the email is guaranteed to be sent eventually, not instantly.
- **A cache in front of Dog CEO** trades a little memory for speed and fewer calls to a service we don't control.

### Design patterns

| Pattern | Where | Why it fits |
| --- | --- | --- |
| Adapter | breed-service: `DogCeoAdapter implements BreedSource` | Dog CEO's JSON shape (`{"message": ..., "status": "success"}`) is not ours and can't be changed; the adapter converts it into our breed names and photo lists. |
| Proxy | breed-service: `CachingBreedSource implements BreedSource` | Same interface as the adapter, but keeps the breed list after the first call so repeat requests skip the slow network call (the edge-cache idea). |
| Facade | breed-service: `BreedCatalogFacade` (`search`, `details`, `allTraits`) | A breed page needs the breed list, photos and trait data; the controllers make one call instead of knowing the breed source and the trait catalog. Added by refactoring (see [refactoring.md](refactoring.md)). |
| Strategy | match-inquiry-service: `MatchStrategy` (`ApartmentFriendly`, `ActiveOwner`, `FamilyWithKids`, `RightSize`) | The scoring rule is chosen at run time from the "what matters most" answer; a new rule is one new class. |
| Chain of Responsibility | match-inquiry-service: `InquiryCheck` (`RequiredFields` → `EmailFormat` → `KnownContactMethod` → `BreedExists`), linked in `InquiryCheckConfig` | Each check rejects the inquiry or passes it on; the order matters (cheap local checks before the network call to breed-service), and a check can be added or moved without touching the others or the controller. Added by refactoring (see [refactoring.md](refactoring.md)). |
| Builder | match-inquiry-service: `Inquiry.builder()` | An inquiry has required fields (breed, name, email) and optional ones (phone, message). |
| Factory method | notification-worker: `NotifierFactory.create(contactMethod)` returns `Notifier` (`EmailNotifier`, `LogNotifier`) | The listener never picks the concrete notifier; a new channel is one class plus one case. |
| Mediator | RabbitMQ between match-inquiry-service and notification-worker | The services never call each other; each only talks to the broker, which delivers the messages. |
| Observer | Fanout exchange `inquiries`; the notify and audit listeners each subscribe with their own queue | Several subscribers react to one event; a new subscriber is added without touching the publisher. |


### Relationships

- `BreedSource`, `MatchStrategy` and `Notifier` are **interfaces** (can-do: supply breeds, score a breed, notify a buyer).
- `CachingBreedSource` → `BreedSource`: **aggregation**, the real source (the adapter) is created outside and passed into the constructor.
- `DogCeoAdapter` → `RestClient`: **aggregation**, passed in by Spring.
- `BreedCatalogFacade` → `BreedSource` and `TraitCatalog`: **aggregation**, both passed in by Spring; `BreedController` and `TraitController` hold only the facade.
- `NotifierFactory` → `JavaMailSender`: **aggregation**, passed in by Spring. The factory creates `EmailNotifier` (handing it the mail sender) or `LogNotifier` with `new` in a `switch`.
- `InquiryCheck` is an **abstract class** (is-a): every check shares the code that passes the request on. Each check → the next `InquiryCheck`: **aggregation**, passed into the constructor by `InquiryCheckConfig`. `BreedExists` → `BreedClient`: **aggregation**.
- `Inquiry.Builder` → `Inquiry`: the builder creates the inquiry with `new` in `build()`.

## 5. UML

### Deployment and message flow

See section 4.

### Sequence: take the quiz (UC3)

![Sequence: quiz](../uml/QuizSequence.png)

Source: [../uml/QuizSequence.puml](../uml/QuizSequence.puml)

### Sequence: send an inquiry and get notified (UC4 + UC5)

![Sequence: inquiry](../uml/InquirySequence.png)

Source: [../uml/InquirySequence.puml](../uml/InquirySequence.puml)

### Class diagrams

One per service, so each stays readable.

![breed-service classes](../uml/BreedServiceClasses.png)

![match-inquiry-service classes](../uml/MatchInquiryClasses.png)

![notification-worker classes](../uml/NotificationWorkerClasses.png)

Sources: [BreedServiceClasses.puml](../uml/BreedServiceClasses.puml), [MatchInquiryClasses.puml](../uml/MatchInquiryClasses.puml), [NotificationWorkerClasses.puml](../uml/NotificationWorkerClasses.puml)

## 6. Prompts

See [docs/prompts.md](../../docs/prompts.md).
