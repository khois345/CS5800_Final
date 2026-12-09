# Part 1: Coffee Shop Ordering (Monolith)

## 1. Context

A small coffee shop takes orders on paper. Prices are inconsistent, add-on combinations are hard to price, and customers don't know when their drink is ready.

This app is one Java console program at the counter. The cashier enters the order, payment sends it to the barista, the barista marks it ready and picked up, and the customer is notified when it is ready.

Out of scope: user accounts, a database, real payments, inventory.

## 2. Requirements

### Functional

| ID | Requirement |
| --- | --- |
| FR1 | Show one shared menu of drinks and add-ons with prices. |
| FR2 | Create a drink by name: espresso, americano, latte, cappuccino. Reject unknown names. |
| FR3 | Add any add-ons (milk, extra shot, syrup) in any combination, even twice. Price and description update each time. |
| FR4 | An order needs a customer name and at least one drink. Pickup time (with am/pm, like 8am) and notes are optional. |
| FR5 | Order total = sum of its drinks, add-ons included. |
| FR6 | Pay by cash (ask for more until covered, then give change) or card (16 digits, spaces allowed). An order is paid only once. |
| FR7 | Status: Placed → Preparing → Ready → Picked up. Paying starts preparation; an unpaid order never reaches the barista. |
| FR8 | Cancel while Placed or Preparing; a paid order is refunded. Ready or Picked up cannot be cancelled. |
| FR9 | The barista display shows every status change. The customer is notified when the order is Ready. |
| FR10 | List all orders: customer, status, total, items, pickup time (ASAP if none), notes. |

### Non-functional

| ID | Requirement |
| --- | --- |
| NFR1 | Java 20, Maven, one machine, no external services. |
| NFR2 | A new drink or add-on is one class plus one menu entry; callers don't change. |
| NFR3 | Every requirement has an automated test (JUnit 5 unit tests and Given/When/Then acceptance tests). |
| NFR4 | Bad input shows an error and asks the same question again; the program never crashes. |

## 3. Use cases

Actors: **Customer** (orders and pays through the cashier) and **Barista** (prepares and hands off orders).

![Use case diagram](../uml/UseCase.png)

Each Given/When/Then below is one acceptance test.

**UC1 View menu** (FR1)
- Given the shop is open, when the menu is shown, then every drink and add-on is listed with its price.

**UC2 Place order** (FR2–FR5)
- Flow: name → drink → add-ons → more drinks? → pickup time and notes → total → pay (UC3).
- Given a latte with milk and an extra shot, when the order is placed, then the total is $5.00 and the item reads "Latte, milk, extra shot".
- Given a blank name, when it is entered, then an error is shown and the name is asked again.
- Given no drinks, when the order is built, then it is rejected.
- Given an answer other than y or n to "Another drink?", then an error is shown and it is asked again.
- Given an unknown drink, then an error is shown and it is asked again.
- Given a pickup time without am/pm (such as 25:00), then an error is shown and it is asked again.

**UC3 Pay for order** (FR6, FR7)
- Given a $3.75 order, when paying $5.00 cash, then change is $1.25 and the order is Preparing.
- Given a $3.75 order, when paying $1.00 cash, then the customer is asked for $2.75 more, then gets change.
- Given an invalid card number, then an error is shown and it is asked again until valid (such as 1111 1111 1111 1111).
- Given a payment method other than cash or card, then an error is shown and it is asked again.
- Given a cash amount that is not a positive number (abc, -5), then an error is shown and it is asked again.
- Given a paid order, when paying again, then it is rejected.

**UC4 Mark ready / picked up** (FR7)
- Given a paid order, when the barista marks it, then it is Ready; marked again, it is Picked up.
- Given an unpaid order, when the barista tries to start it, then it is refused.
- Given a picked-up order, when the barista marks it, then it is refused.
- Given an order number that is not a number or doesn't exist, then an error is shown and it is asked again.

**UC5 Cancel order** (FR8)
- Given a paid order being prepared, when cancelled, then it is Cancelled and refunded.
- Given a ready or picked-up order, when cancelled, then it is refused.

**UC6 Get ready notification** (FR9)
- Given a paid order with both listeners attached, when it becomes Ready, then the barista display shows the change and the customer gets "your order is ready".

**UC7 List orders** (FR10)
- Given two placed orders, when listed, then both show customer, status, total, items, pickup time (ASAP if none) and notes.

## 4. Architecture

One Java program. The console (`InitCoffeeShop`) only asks questions and prints answers. Every shop action goes through one entry point, `CoffeeShopFacade`, which uses the packages below. Nothing calls the console back; when an order changes status, the listeners print the message themselves.

![Architecture](../uml/Architecture.png)

| Package | Job |
| --- | --- |
| `shop` | One entry point for the console: drinks, place, advance, cancel, list orders. |
| `menu` | The one price list. |
| `drink` | Create drinks and wrap them with add-ons. |
| `order` | Build orders, move through statuses, notify listeners. |
| `payment` | Cash and card behind one interface. |

### Design patterns

| Pattern | Where | Why it fits |
| --- | --- | --- |
| Singleton | `Menu.getInstance()` | Every part of the shop reads the same prices. |
| Factory method | `DrinkFactory.create(name)` returns `Drink` | Callers never `new` a drink; a new drink is one class plus one case. |
| Decorator | `AddOn` with `Milk`, `ExtraShot`, `Syrup` | Add-ons stack at run time, no subclass per combination. |
| Builder | `Order.Builder` | Required and optional fields; callers set only what they know. |
| Strategy | `PaymentStrategy` passed to `Order.checkout()` | Cash or card is picked at run time; the order doesn't care which. |
| State | `OrderState`: `Placed`, `Preparing`, `Ready`, `PickedUp`, `Cancelled` | Each state decides what `next()` and `cancel()` do and switches itself; no if/else on status. |
| Observer | `Order` fires `status` (`PropertyChangeSupport`); `BaristaDisplay`, `CustomerNotifier` listen | Several parties react without the order knowing them. |
| Facade | `CoffeeShopFacade` | The console makes one call instead of knowing the factory, add-ons, builder, listeners and order list. Added by refactoring. |

### Relationships

| Kind | Where |
| --- | --- |
| Interface (can-do) | `Drink`, `PaymentStrategy`, `OrderState` |
| Abstract class (is-a) | `AddOn` (shares the wrapped drink), `BaseDrink` (shares name and price lookup; DRY, not a pattern) |
| Aggregation (passed in) | `AddOn` → wrapped `Drink`; `Order` → drinks and listeners |
| Composition (`new` inside) | `Order` → `PropertyChangeSupport` and current state; `CoffeeShopFacade` → order list |
| Dependency (per call) | `checkout(PaymentStrategy)` |

## 5. UML

Sources for every diagram are in [../uml/](../uml/).

**Class diagram**

![Class diagram](../uml/ClassDiagram.png)

**Order states**

![Order state diagram](../uml/OrderState.png)

**Sequence: place and pay (UC2 + UC3)**

![Sequence: place and pay](../uml/PlaceOrderSequence.png)

**Sequence: order becomes ready (UC4 + UC6)**

![Sequence: order becomes ready](../uml/OrderReadySequence.png)

## 6. Prompts

See [prompts.md](prompts.md).
