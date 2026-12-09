# Part 1: Refactoring

How each refactor was done: write new tests and add them to `CompleteTestSuite` (red), then change the code until the whole suite passes (green). The acceptance tests never changed, so the app behaves the same for the user.

## Refactor 1: Facade

| | |
| --- | --- |
| **Before** | `InitCoffeeShop` did everything: menu loop, input, picking add-ons with if/else, subscribing listeners, paying, storing and finding orders. |
| **After** | `CoffeeShopFacade` does the shop work (`makeDrink`, `addOn`, `placeOrder`, `markNextStep`, `cancel`, `orders`). The console only asks and prints. |
| **Benefit** | Single responsibility. The console no longer knows the menu, add-ons, listeners or order list, and another front end could reuse the facade. 10 new unit tests. |

## Refactor 2: BaseDrink (DRY)

| | |
| --- | --- |
| **Before** | `Espresso`, `Americano`, `Latte`, `Cappuccino` were four copy-paste classes, each repeating `description()` and its own `Menu` price lookup. |
| **After** | Abstract class `BaseDrink` holds the name, `description()` and the price lookup once. Each drink is just `super("Latte")`. |
| **Benefit** | 26 fewer lines and one place to change pricing. A new drink is one small class plus a menu entry. Covered by `BaseDrinkTest`. |

## How the final code works: request to response

Example: Ana orders a latte with milk, pays $5 cash, and the barista marks it ready.

**Place and pay (menu option 2)**

| Step | What happens | Pattern |
| --- | --- | --- |
| 1 | The console passes the name to `Order.Builder.customer()`, which rejects a blank name. | Builder |
| 2 | `shop.makeDrink("latte")` calls `DrinkFactory.create()`, which returns a `Latte`. Its price comes from `Menu.getInstance()`. | Facade, Factory method, Singleton |
| 3 | `shop.addOn(drink, "milk")` wraps the latte in `Milk`: cost 3.75 + 0.50, description "Latte, milk". | Decorator |
| 4 | The console asks for pickup time and notes, shows the total, and builds a `CashPayment`. | Strategy |
| 5 | `shop.placeOrder(builder, payment)` builds the order (`Placed`), subscribes `BaristaDisplay` and `CustomerNotifier`, and calls `checkout(payment)`. | Observer |
| 6 | `checkout()` calls `payment.pay(total)` without knowing it's cash. Then `Placed.next()` switches the order to `Preparing`. | Strategy, State |
| 7 | The status change fires an event. `BaristaDisplay` prints `[Barista] Order #1: PLACED -> PREPARING`. | Observer |
| 8 | The console prints "Paid with Cash", change $0.75, "Order #1 placed, now preparing." | |

**Mark ready (menu option 3)**

| Step | What happens | Pattern |
| --- | --- | --- |
| 9 | `shop.markNextStep(1)` finds the order and calls `order.next()`. | Facade |
| 10 | `Preparing` switches the order to `Ready`. `BaristaDisplay` prints `PREPARING -> READY`; `CustomerNotifier` prints `[Notify Ana] Your order #1 is ready for pickup!` | State, Observer |

The console never touches the listeners or states directly: it asks, calls the facade, and prints.
