# Part 1: Coffee Shop Ordering (Monolith)

## 1. Context

A small coffee shop takes orders at the counter. A customer picks drinks, customizes them with add-ons, pays, and waits for the barista to call the order. Today this is done on paper, so prices are inconsistent, add-on combinations are hard to price, and customers don't know when their drink is ready.

This application is a single deployable Java console program that runs on one computer at the counter. Customers' orders are entered by the cashier; paying sends the order straight to the barista, who marks it ready and then picked up; the customer is notified when their order is ready.

Out of scope: user accounts, persistence to a database, real payment processing, inventory.

## 2. Requirements

### Functional

| ID | Requirement |
| --- | --- |
| FR1 | Show one shared menu of drinks and add-ons with prices. |
| FR2 | Create a drink by name (espresso, americano, latte, cappuccino). Unknown names are rejected. |
| FR3 | Add any number of add-ons (milk, extra shot, syrup) to a drink, in any combination, including the same add-on twice. Price and description update with each add-on. |
| FR4 | An order needs a customer name and at least one drink. Pickup time and notes are optional; a pickup time must use am/pm, such as 8am or 9:30pm. |
| FR5 | The order total is the sum of its drinks, including add-ons. |
| FR6 | Pay by cash (asks for more money until the total is covered, then returns change), or card (16 digits, spaces allowed, such as 1111 1111 1111 1111; asks again until valid). An order can be paid only once. |
| FR7 | An order moves Placed → Preparing → Ready → Picked up. Successful payment starts preparation automatically; an unpaid order never reaches the barista. The barista marks it Ready, then Picked up. |
| FR8 | An order can be cancelled while Placed or Preparing; a paid order is refunded. Once Ready or Picked up it cannot be cancelled. |
| FR9 | The barista display shows every status change. The customer is notified when the order is Ready. |
| FR10 | List all orders with customer, status, total, items, pickup time (ASAP if none) and notes. |

### Non-functional

| ID | Requirement |
| --- | --- |
| NFR1 | Java 20, Maven, runs on one machine with no external services. |
| NFR2 | Adding a new drink or add-on changes one class plus one menu entry, not the callers. |
| NFR3 | Every requirement has an automated test (JUnit 5 unit tests and Given/When/Then acceptance tests). |
| NFR4 | Invalid input shows an error message and the same question is asked again until the answer is valid; it never crashes the program. |

## 3. Use cases

Actors: **Customer** (orders and pays, through the cashier), **Barista** (prepares and hands off orders).

![Use case diagram](../uml/UseCase.png)

Source: [../uml/UseCase.puml](../uml/UseCase.puml)

Each use case's acceptance criteria are written as Given/When/Then; each becomes one acceptance test.

**UC1 View menu** (FR1)
- Given the shop is open, when the customer views the menu, then every drink and add-on is listed with its price.

**UC2 Place order** (FR2–FR5)
- Main flow: enter customer name → choose a drink → add zero or more add-ons → repeat for more drinks → optional pickup time and notes → see total → pay (UC3).
- Given a latte with milk and an extra shot, when the order is placed, then the total is $5.00 and the item reads "Latte, milk, extra shot".
- Given a blank customer name, when it is entered, then an error is shown and the name is asked again.
- Given an order with no drinks, when it is built, then it is rejected.
- Given an answer other than y or n to "Another drink?", when it is entered, then an error is shown and the question is asked again.
- Given an unknown drink name, when it is chosen, then an error is shown and the customer is asked again until a valid drink is entered.
- Given a pickup time without am/pm (such as 25:00), when it is entered, then an error is shown and the customer is asked again.

**UC3 Pay for order** (FR6, FR7)
- Given a $3.75 order, when the customer pays $5.00 cash, then payment succeeds, change is $1.25, and the order is Preparing.
- Given a $3.75 order, when the customer gives $1.00 cash, then they are asked to insert $2.75 more until the total is covered, and then get their change.
- Given a $3.75 order, when the customer enters an invalid card number, then an error is shown and they are asked again until a valid one (such as 1111 1111 1111 1111) is entered.
- Given a payment method other than cash or card, when it is entered, then an error is shown and the method is asked again.
- Given a cash amount that is not a positive number (such as abc or -5), when it is entered, then an error is shown and the amount is asked again.
- Given a paid order, when payment is attempted again, then it is rejected.

**UC4 Mark order ready / picked up** (FR7)
- Given a paid order (Preparing), when the barista marks it, then it is Ready; when the barista marks it again, then it is Picked up.
- Given an unpaid order, when the barista tries to start it, then it is refused.
- Given a picked-up order, when the barista marks it, then it is refused.
- Given an order number that is not a number or does not exist, when it is entered, then an error is shown and the number is asked again.

**UC5 Cancel order** (FR8)
- Given a paid order being prepared, when the customer cancels, then its status is Cancelled and it is marked refunded.
- Given a ready or picked-up order, when the customer cancels, then it is refused.

**UC6 Get ready notification** (FR9)
- Given a paid order with the barista display and customer notifier attached, when it becomes Ready, then the barista display shows the change and the customer receives "your order is ready".

**UC7 List orders** (FR10)
- Given two placed orders, when the barista lists orders, then both appear with customer, status, total, items, pickup time (ASAP if none) and notes.

## 4. Architecture

One Java program (one Maven project) running on one computer. The console menu (`InitCoffeeShop`) reads what the user types and calls one entry point, `CoffeeShopFacade`, which works with four packages that hold the prices, drinks, orders and payments. The console only asks questions and prints answers, and the logic never calls the console menu back. When an order changes status, the listeners (`BaristaDisplay`, `CustomerNotifier`) print the message themselves.

![Architecture](../uml/Architecture.png)

Source: [../uml/Architecture.puml](../uml/Architecture.puml)

| Package | Responsibility |
| --- | --- |
| `shop` | One entry point for the console: menu, drinks, placing, advancing, cancelling and listing orders. |
| `menu` | Single source of drink and add-on prices. |
| `drink` | Creating drinks and wrapping them with add-ons. |
| `order` | Building orders, status lifecycle, notifying listeners. |
| `payment` | Payment methods behind one interface. |

### Design patterns

| Pattern | Where | Why it fits |
| --- | --- | --- |
| Singleton | `menu.Menu.getInstance()` | Every part of the shop must read the same prices. |
| Factory method | `drink.DrinkFactory.create(name)` returns `Drink` | Callers never `new` a concrete drink; a new drink is one class plus one case. |
| Decorator | `drink.AddOn` with `Milk`, `ExtraShot`, `Syrup` | Add-ons stack at run time without a subclass per combination (avoids class explosion). |
| Builder | `order.Order.Builder` | An order has required and optional fields; callers set only what they know. |
| Strategy | `payment.PaymentStrategy` passed to `Order.checkout()` | The payment method is chosen at run time; the order doesn't care which. |
| State | `order.OrderState`: `Placed`, `Preparing`, `Ready`, `PickedUp`, `Cancelled` | Allowed actions depend on status (e.g. cancel is allowed while Preparing, refused once Ready); each state switches itself, no if/else on status. |
| Observer | `Order` fires `status` via `PropertyChangeSupport`; `BaristaDisplay`, `CustomerNotifier` listen | Several parties react to a status change without the order knowing them. |
| Facade | `shop.CoffeeShopFacade` | The console makes one call (e.g. `placeOrder`) instead of knowing the factory, decorators, builder, listeners and order list. Added during refactoring. |

### Relationships

- `Drink` is an **interface** (can-do: describe and price itself). `AddOn` is an **abstract class** (is-a drink, shares the wrapped-drink field). `BaseDrink` is an **abstract class** holding the shared name and menu price lookup for `Espresso`, `Americano`, `Latte`, `Cappuccino` (DRY, not counted as a pattern).
- `AddOn` → `Drink`: **aggregation**, the wrapped drink is created outside and passed in.
- `Order` → `Drink` items and listeners: **aggregation**, passed in through the builder and `addListener`.
- `Order` → `PropertyChangeSupport` and its current `OrderState`: **composition**, created inside with `new`.
- `PaymentStrategy` is passed into `checkout()` per call (dependency, not stored).
- `CoffeeShopFacade` → its order list: **composition**, created inside with `new`. It uses the shared `Menu` Singleton rather than creating one.

## 5. UML

### Class diagram

![Class diagram](../uml/ClassDiagram.png)

Source: [../uml/ClassDiagram.puml](../uml/ClassDiagram.puml)

### Order state diagram

![Order state diagram](../uml/OrderState.png)

Source: [../uml/OrderState.puml](../uml/OrderState.puml)

### Sequence: place and pay for an order (UC2 + UC3)

![Sequence: place and pay](../uml/PlaceOrderSequence.png)

Source: [../uml/PlaceOrderSequence.puml](../uml/PlaceOrderSequence.puml)

### Sequence: order becomes ready (UC4 + UC6)

![Sequence: order becomes ready](../uml/OrderReadySequence.png)

Source: [../uml/OrderReadySequence.puml](../uml/OrderReadySequence.puml)

## 6. Prompts

See [docs/prompts.md](../../docs/prompts.md).
