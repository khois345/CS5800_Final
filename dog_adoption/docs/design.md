# Part 2: Dog Adoption Helper (Distributed)

## 1. Context

People often pick a dog breed by looks, then find it doesn't fit their home: too big for an apartment, too energetic, not good with kids. Breeders then get vague emails with no breed or contact details.

This app helps a future owner choose a breed and contact a breeder. They browse breeds with real photos, take a quiz that ranks breeds for their situation, and send an inquiry. The inquiry is confirmed by email, without making the person wait for the email.

It is a distributed system: three Spring Boot services plus a RabbitMQ broker, started together with Docker Compose. Breed names and photos come from the public Dog CEO API (`https://dog.ceo/api`).

Out of scope: user accounts, payments, a real breeder directory, real email delivery (emails go to a local test inbox), breed detection from photos.

## 2. Requirements

### Functional

| ID | Requirement |
| --- | --- |
| FR1 | List all breeds from Dog CEO, sorted, with search by name. |
| FR2 | Show a breed: 3 random photos plus our traits (size, energy, good with kids, apartment friendly) when we have them. Unknown breed → 404. |
| FR3 | Cache the breed list after the first call, so Dog CEO isn't called again. |
| FR4 | Quiz: home (apartment, house), activity (low, medium, high), young kids (yes, no), size (small, medium, large, any), and what matters most (apartment, activity, kids, size). Returns the top 3 breeds with a score and reason. |
| FR5 | "What matters most" picks the scoring rule. |
| FR6 | Send an inquiry: breed, name, email, contact method (email or log), optional phone and message. Name, email and a real breed are required, the email must look valid, and the contact method must be email or log. Otherwise 400 with the reason. |
| FR7 | A valid inquiry is stored with an id, returns 201 at once, and is published to the broker. It can be looked up by id. |
| FR8 | The worker contacts the buyer the way they asked: email to the test inbox, or a log line. |
| FR9 | A second, independent subscriber writes every inquiry to an audit log. |
| FR10 | If the worker is down, inquiries are still accepted and delivered when it comes back. |

### Non-functional

| ID | Requirement |
| --- | --- |
| NFR1 | Java 20 (Docker builds with JDK 21), Spring Boot 4, Maven; one Docker Compose file starts everything. |
| NFR2 | Services talk only through REST (synchronous) or RabbitMQ (asynchronous); no shared database or code. |
| NFR3 | Every requirement has a test. Unit tests fake Dog CEO and RabbitMQ; one Given/When/Then acceptance class per use case. |
| NFR4 | If Dog CEO is down, the API returns 503 with a clear message, never a stack trace. |
| NFR5 | A new scoring rule, notifier, check or subscriber is one class plus one registration. |

## 3. Use cases

Actors: **Future owner** (uses the web page), **Breeder** (receives inquiries; the audit log in this version), **Dog CEO API** (external).

![Use case diagram](../uml/UseCase.png)

Each Given/When/Then below is one acceptance test.

**UC1 Browse breeds** (FR1, FR3)
- Flow: open the page → see all breeds → type to filter.
- Given Dog CEO returns its list, when the breeds are requested, then all are shown sorted.
- Given Dog CEO returns its list, when searching "RET", then only breeds containing it are shown, ignoring case.
- Given the list was loaded once, when it is requested again, then Dog CEO is not called again.
- Given Dog CEO is down, when the breeds are requested, then 503 "Breed data is unavailable, try again later".

**UC2 View breed details** (FR2, FR3)
- Flow: pick a breed → see photos and traits.
- Given beagle (we have its traits), when its details are requested, then up to 3 photos and its traits are returned.
- Given a breed without trait data, then photos are returned and traits are marked unknown.
- Given an unknown breed, then 404 "Unknown breed: X".

**UC3 Take the quiz** (FR4, FR5)
- Flow: answer five questions → see the top 3 with scores and reasons → view one (UC2) or ask about it (UC4).
- Given apartment, low activity, no kids, apartment matters most, then 3 breeds are returned and the top one is apartment friendly.
- Given house, high activity, activity matters most, then the top breed has high energy.
- Given house, medium activity, small size, size matters most, then the top breed is small with medium energy.
- Given young kids, kids matters most, then every returned breed is good with kids.
- Given a missing or unknown answer, then 400 names it.

**UC4 Send an inquiry** (FR6, FR7)
- Flow: fill in name, email, contact method, optional phone and message → submit → "Inquiry #id sent".
- Given a valid inquiry for beagle, then 201 with an id, and the inquiry can be fetched by that id.
- Given no name, then 400 "Buyer name is required".
- Given the email "ana-at-mail", then 400 "Email must look like name@example.com".
- Given a breed that doesn't exist, then 400 "Unknown breed: X".
- Given the contact method "pigeon", then 400 "Contact method must be email or log".
- Given an id that doesn't exist, when fetched, then 404.

**UC5 Get notified** (FR8, FR9, FR10)
- Flow: inquiry published → worker contacts the buyer → audit log records it.
- Given an inquiry asking for email, then an email with the breed in the subject arrives in the test inbox.
- Given an inquiry asking for log only, then the worker logs it and sends no email.
- Given any inquiry, then the audit subscriber records it too.
- Given the worker is stopped, when an inquiry is sent, then it still gets 201, and the email arrives after the worker starts.

## 4. Architecture

Three services, a message broker, a test mail server and one external API. Each runs in its own Docker container.

![Deployment and message flow](../uml/Deployment.png)

### Services and the data each owns

| Service | Port | Job | Data it owns |
| --- | --- | --- | --- |
| `breed-service` | 8081 | Web page and breed API; the only caller of Dog CEO. | Trait data; cached breed list. |
| `match-inquiry-service` | 8082 | Quiz and inquiries; publishes each inquiry. | Inquiries (in memory). |
| `notification-worker` | none | Listens for inquiries; sends email or logs; writes the audit log. | Nothing stored. |
| RabbitMQ | 5672, 15672 | Fanout exchange `inquiries`, one durable queue per subscriber. | Messages waiting for delivery. |
| Mailpit | 1025, 8025 | Test mail server with a web inbox. | Received emails. |
| Dog CEO API | external | Breed names and photo URLs. | Theirs; we only read it. |

### How they talk

| # | From → To | Kind | What |
| --- | --- | --- | --- |
| 1 | Browser → breed-service | REST, sync | `GET /api/breeds`, `GET /api/breeds/{name}` |
| 2 | Browser → match-inquiry-service | REST, sync | `POST /api/matches`, `POST /api/inquiries`, `GET /api/inquiries/{id}` |
| 3 | match-inquiry-service → breed-service | REST, sync | `GET /api/traits` (quiz), `GET /api/breeds` (does the breed exist?) |
| 4 | match-inquiry-service → RabbitMQ | async | publish to the `inquiries` exchange, then return 201 at once |
| 5 | RabbitMQ → notification-worker | async, pub-sub | queues `inquiry.notify` and `inquiry.audit` each get a copy |
| 6 | notification-worker → Mailpit | SMTP | the confirmation email |

### REST API

| Service | Endpoint | Success | Errors |
| --- | --- | --- | --- |
| breed-service | `GET /api/breeds?search=bea` | 200, breed names | 503 |
| breed-service | `GET /api/breeds/{name}` | 200, `{name, photos, traits}` | 404, 503 |
| breed-service | `GET /api/traits` | 200, list of traits | none |
| match-inquiry-service | `POST /api/matches` | 200, top 3 `{breed, score, reason}` | 400 |
| match-inquiry-service | `POST /api/inquiries` | 201, `{id, status}` | 400 |
| match-inquiry-service | `GET /api/inquiries/{id}` | 200, the inquiry | 404 |

### Why this design

- **Separate services** for separate reasons to change: breed data depends on a third-party API, scoring rules on product ideas, notification channels on operations.
- **REST only where an answer is needed now** (breeds, matches, "was my inquiry accepted?"). It is tight coupling, so we keep it small.
- **A queue for work that can wait** (email). The inquiry service never waits for, or knows about, the worker. Trade-off: reliability over speed. The buyer gets 201 fast, and the email is sent eventually, even if the worker was down.
- **A cache in front of Dog CEO**: a little memory for speed and fewer calls to a service we don't control.

### Design patterns

| Pattern | Where | Why it fits |
| --- | --- | --- |
| Adapter | breed-service: `DogCeoAdapter implements BreedSource` | Dog CEO's JSON (`{"message": ..., "status": "success"}`) isn't our shape and we can't change it; the adapter converts it. |
| Proxy | breed-service: `CachingBreedSource implements BreedSource` | Same interface; keeps the breed list after the first call, so repeat requests skip the network (edge cache). |
| Facade | breed-service: `BreedCatalogFacade` | Controllers make one call (`search`, `details`, `allTraits`) instead of knowing the source and trait catalog. Added by refactoring. |
| Strategy | match-inquiry-service: `MatchStrategy` (`ApartmentFriendly`, `ActiveOwner`, `FamilyWithKids`, `RightSize`) | "What matters most" picks the scoring rule at run time; a new rule is one class. |
| Chain of Responsibility | match-inquiry-service: `InquiryCheck` (`RequiredFields` → `EmailFormat` → `KnownContactMethod` → `BreedExists`) | Each check rejects or passes on; cheap checks run before the network call; checks can be added or moved without touching others. Added by refactoring. |
| Builder | match-inquiry-service: `Inquiry.builder()` | Required fields (breed, name, email) plus optional ones (phone, message). |
| Factory method | notification-worker: `NotifierFactory.create(contactMethod)` returns `Notifier` | The listener never picks `EmailNotifier` or `LogNotifier`; a new channel is one class plus one case. |
| Mediator | RabbitMQ between match-inquiry-service and notification-worker | The services never call each other; each only talks to the broker. |
| Observer | Fanout exchange `inquiries`; notify and audit listeners each have their own queue | Several subscribers react to one event; adding one doesn't touch the publisher. |

### Relationships

| Kind | Where |
| --- | --- |
| Interface (can-do) | `BreedSource`, `MatchStrategy`, `Notifier` |
| Abstract class (is-a) | `InquiryCheck`: every check shares the pass-on code |
| Aggregation (passed in) | `CachingBreedSource` → real `BreedSource`; `DogCeoAdapter` → `RestClient`; `BreedCatalogFacade` → `BreedSource` and `TraitCatalog`; each `InquiryCheck` → next check; `BreedExists` → `BreedClient`; `NotifierFactory` → `JavaMailSender` |
| Created with `new` | `NotifierFactory` creates `EmailNotifier` or `LogNotifier`; `Inquiry.Builder` creates the `Inquiry` |

## 5. UML

Sources for every diagram are in [../uml/](../uml/). The deployment diagram is in section 4.

**Sequence: take the quiz (UC3)**

![Sequence: quiz](../uml/QuizSequence.png)

**Sequence: send an inquiry and get notified (UC4 + UC5)**

![Sequence: inquiry](../uml/InquirySequence.png)

**Class diagrams, one per service**

![breed-service classes](../uml/BreedServiceClasses.png)

![match-inquiry-service classes](../uml/MatchInquiryClasses.png)

![notification-worker classes](../uml/NotificationWorkerClasses.png)

## 6. Prompts

See [prompts.md](prompts.md).
