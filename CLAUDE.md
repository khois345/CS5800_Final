# CS5800 final project

Source: CS 5800 lectures, weeks 1 to 14. Use the concepts and design patterns we have learned when generating or refactoring code for this project. Language: Java 17+, Maven, JUnit 5.

## How the professor wants patterns used

- Only use patterns from the course list below (the 23 Gang of Four patterns). Do not count ideas outside the Gang of Four list, such as Repository, Model-View-Controller or Data Transfer Object, as one of the 7 patterns; they may still be used, just not counted.
- For every pattern, be able to say **why** it fits, not just its name. Add a short Javadoc on each pattern class: `Pattern: X. Why: ...`.
- He asks about relationships in every pattern. Make them explicit:
  - **Interface** = a capability ("can-do"). **Abstract class** = a generic container with shared code ("is-a").
  - **Aggregation** ("has-a") = the part is created outside and passed into the constructor. Most patterns use this.
  - **Composition** ("owns-a") = the part is created inside with `new`.
- Design goals: encapsulate what varies, favor composition/aggregation over inheritance (avoid class explosion), program to interfaces, loose coupling. Follow SOLID and DRY.
- Observer in Java: `java.util.Observer`/`Observable` are deprecated (Java 9). Use `PropertyChangeSupport` in the subject and `PropertyChangeListener` in observers, or a plain custom listener interface.
- Prefer unchecked exceptions; wrap third-party exceptions in one of our own; return `Optional` instead of `null`.
- Clean Code: small methods, clear names, read top to bottom (callee right below caller), low instance-variable count per class.
- Patterns are for reliability and change, not for prototypes. Don't add a pattern where it buys nothing.

## All 23 patterns: intent and the clue in code

| Pattern | Type | Use it when | Clue in the code |
| --- | --- | --- | --- |
| Singleton | Creational | Exactly one shared instance | `private` constructor + `static getInstance()` |
| Builder | Creational | Many fields, callers know only some | Setters `return this;` + one `build()` |
| Factory method | Creational | Caller shouldn't pick the subtype | `switch` on a type returning `new` subtypes as the abstract type |
| Abstract Factory | Creational | A matching family of objects | Interface with several `create...()`, one class per family |
| Prototype | Creational | Many near-identical objects fast | `implements Cloneable`, `super.clone()` |
| Adapter | Structural | A class you can't change has the wrong interface | Implements A, holds an unrelated type, converts each call |
| Bridge | Structural | Two dimensions multiply subclasses | Abstract class takes a second-dimension interface in its constructor |
| Decorator | Structural | Add behavior to an object at run time | Implements A, wraps an A, adds work before/after delegating |
| Facade | Structural | One simple entry over a complex subsystem | One method creates and calls several objects |
| Flyweight | Structural | Thousands of objects repeat the same data | `HashMap` returns one shared immutable object per key |
| Composite | Structural | Treat a group and a single item the same | Implements A, holds `List<A>`, loops and forwards |
| Proxy | Structural | Slow, remote or guarded object; caching | Implements A, holds the real A, creates it lazily / caches / checks access |
| Chain of Responsibility | Behavioral | Several handlers, order may change | Handler holds `next` (passed in); handles or passes on |
| Command | Behavioral | Run later, batch, or undo requests | `execute()` per action; an invoker stores and runs them |
| Interpreter | Behavioral | Check/convert input against grammar rules | `interpret(String)` per rule |
| Iterator | Behavioral | Walk a collection, maybe by a criterion | `implements Iterator`, `hasNext()`/`next()` |
| Mediator | Behavioral | Many classes would talk to each other | One class runs the flow; the others never call each other |
| Memento | Behavioral | Undo / restore earlier state | `save()` stores state in a separate object, `undo()` restores |
| Observer | Behavioral | Many objects react when one changes | `addPropertyChangeListener`, `firePropertyChange`, `propertyChange(e)` |
| State | Behavioral | Behavior depends on current state | Field holds current state object; actions delegate to it and it switches state |
| Strategy | Behavioral | Choose the algorithm at run time | Method takes an interface (or lambda) the caller picks |
| Template method | Behavioral | Subclasses repeat the same steps | Abstract class runs fixed steps, subclasses override some (do it while refactoring) |
| Visitor | Behavioral | Outside operation changes many element types | `visit(Bread)`, `visit(Milk)`... |

Look-alikes to keep straight: Decorator adds behavior, Proxy delays/guards/caches, Composite holds a list. Strategy is picked by the caller; State switches itself. Chain stops at one handler; Decorator always passes on. Facade calls subsystems that never call back; Mediator coordinates classes that otherwise would call each other. Adapter wraps one object to fit an interface; Facade simplifies many.

## Distributed systems, as the course frames them

- Synchronous call = client-server, must be **REST** (Spring `@RestController`, JSON, GET/POST/PUT/DELETE, 200/201/4xx/5xx). Tight coupling.
- Asynchronous queue (RabbitMQ, SQS) = **Mediator**: services talk only to the queue. Loose coupling.
- Publish-subscribe (Kafka, RabbitMQ fanout, MQTT) = **Observer**.
- Load balancer / cache / edge server = **Proxy**.
- In the video, be able to say which part is the Mediator, which is the Observer, and which is the synchronous call.
- Trade-off he stresses: reliability vs performance; speed vs memory.

## Part 1: coffee shop ordering monolith (7+ patterns)

| Pattern | Where | Why it fits |
| --- | --- | --- |
| Singleton | `Menu.getInstance()` | One shared menu and prices for the whole shop |
| Factory method | `DrinkFactory.create("latte")` returns `Drink` | Callers never `new` a concrete drink; a new drink is one class plus one case |
| Decorator | `Milk`, `ExtraShot`, `Syrup` wrap `Drink` (`cost()`, `description()`) | Add-ons stack at run time without a subclass per combination (avoids class explosion) |
| Builder | `Order.Builder().customer(..).addItem(..).pickup(..).build()` | Orders have many optional fields |
| Strategy | `PaymentStrategy` (`CashPayment`, `CardPayment`, `MobilePayment`) passed to `checkout()` | Payment method chosen at run time |
| State | `OrderState`: `Placed`, `Preparing`, `Ready`, `PickedUp` (`next()`, `cancel()`) | Allowed actions depend on order status, no if/else on status |
| Observer | `Order` fires `status` change; `Barista` display, `CustomerNotifier` listen | Many parties react when an order becomes Ready |
| Optional extras | Command (place/cancel with undo), Facade (`CoffeeShopFacade.placeOrder(...)` over the above), Template (brewing steps) | Use one if a pattern above turns out thin |

Sketch of the core:

```java
public interface Drink { String description(); double cost(); }

public abstract class AddOn implements Drink {           // Decorator
    protected final Drink drink;                          // aggregation: passed in
    protected AddOn(Drink drink) { this.drink = drink; }
}
public class ExtraShot extends AddOn {
    public ExtraShot(Drink d) { super(d); }
    public String description() { return drink.description() + ", extra shot"; }
    public double cost() { return drink.cost() + 0.75; }
}

public interface PaymentStrategy { boolean pay(double amount); }   // Strategy

public interface OrderState { void next(Order o); void cancel(Order o); }   // State
public class Preparing implements OrderState {
    public void next(Order o) { o.setState(new Ready()); }
    public void cancel(Order o) { throw new IllegalStateException("Already preparing"); }
}

public class Order {                                      // Observer subject
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private OrderState state = new Placed();
    public void addListener(PropertyChangeListener l) { support.addPropertyChangeListener(l); }
    void setState(OrderState s) { OrderState old = state; state = s; support.firePropertyChange("status", old, s); }
}
```

## Part 2: dog buying/adoption helper, distributed (7+ patterns)

Services (Docker Compose): **breed-service** (our REST API, calls the public Dog CEO API `https://dog.ceo/api`), **match-inquiry-service** (quiz matching, publishes inquiries to RabbitMQ), **notification-worker** (consumes from RabbitMQ). No breed detection.

| Pattern | Where | Why it fits |
| --- | --- | --- |
| Adapter | `DogCeoAdapter implements BreedSource` converts Dog CEO JSON (`{"message":..., "status":"success"}`) into our `Breed` | Third-party API we can't change has the wrong shape |
| Proxy | `CachingBreedSource implements BreedSource` caches the adapter's results (like his song service proxy) | Avoid slow repeat network calls; the edge-cache idea |
| Facade | `BreedCatalogFacade` combines breed list, photos and trait data for the controller | Controller makes one call instead of three |
| Strategy | `MatchStrategy` (`ApartmentFriendly`, `ActiveOwner`, `FamilyWithKids`) scores breeds from quiz answers | Matching rule chosen at run time from the user's answers |
| Builder | `Inquiry.builder().breed(..).buyerName(..).email(..).message(..).build()` | Inquiry has many optional fields |
| Factory method | `NotifierFactory.create(type)` returns `Notifier` (`EmailNotifier`, `LogNotifier`) in the worker | Worker never picks the concrete notifier |
| Mediator | RabbitMQ queue between match-inquiry-service and notification-worker | Course: an async queue is the Mediator; the services never call each other |
| Observer | Publish-subscribe on a fanout exchange: worker(s) subscribe to `inquiry.created` | Course: pub-sub is Observer; add subscribers without touching the publisher |
| Optional extras | Chain of Responsibility (validate inquiry: required fields, then email format, then breed exists), Singleton (one RabbitMQ connection/config holder; Spring beans are singletons by default) | Use if needed |

Sketch:

```java
public interface BreedSource { List<String> allBreeds(); List<String> photos(String breed, int n); }

public class DogCeoAdapter implements BreedSource {            // Adapter over the public API
    private final RestClient http;                              // aggregation: passed in
    public DogCeoAdapter(RestClient http) { this.http = http; }
    public List<String> photos(String breed, int n) {
        DogCeoResponse r = http.get().uri("/breed/{b}/images/random/{n}", breed, n)
                               .retrieve().body(DogCeoResponse.class);
        return r.message();                                     // converts their shape to ours
    }
    // allBreeds() reads /breeds/list/all the same way
}

public class CachingBreedSource implements BreedSource {       // Proxy: same interface, caches
    private final BreedSource real;
    private List<String> breeds;
    public CachingBreedSource(BreedSource real) { this.real = real; }
    public List<String> allBreeds() {
        if (breeds == null) breeds = real.allBreeds();         // slow first time only
        return breeds;
    }
    public List<String> photos(String b, int n) { return real.photos(b, n); }
}

public interface MatchStrategy { int score(Breed b, QuizAnswers a); }   // Strategy
```

## Tests and deliverables (from the spec)

- Unit tests (JUnit 5): one concept per test, Build-Operate-Check, FIRST (Fast, Independent, Repeatable, Self-validating, Timely). Mock the Dog CEO API and RabbitMQ in unit tests.
- Acceptance tests: one per use case, written as Given/When/Then, run against the running app (or Testcontainers for RabbitMQ).
- Refactor after generating: write working "dirty" code first, then refactor with tests green. Record before/after and the benefit for each change (split low-cohesion classes, rename, extract a pattern such as Template from duplicated steps).
- Docs per part: context, requirements, use cases, architecture, UML (PlantUML or Mermaid: class, sequence, and for Part 2 a component/deployment view of services and message flow), and the prompts used.
- For each pattern write: name, file/class where it appears, and one or two sentences on why it fits.
