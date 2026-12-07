# Part 1: Refactoring summary

Each refactoring was done test first: new tests were written and added to `CompleteTestSuite` (red), then the code was changed until the whole suite passed (green). The acceptance tests did not change, which shows the app behaves the same from the user's side.

| # | Before | After | Benefit |
| --- | --- | --- | --- |
| 1 | `InitCoffeeShop` did everything: menu loop, input, choosing add-ons with an if/else chain, subscribing listeners, paying, storing orders, finding orders by number. | `CoffeeShopFacade` (Facade) owns the shop actions: `makeDrink`, `addOn`, `placeOrder`, `markNextStep`, `cancel`, `orders`. `InitCoffeeShop` only asks questions and prints answers. | Single responsibility: the console no longer knows the menu, the add-on classes, the listeners or the order list. A different front end (for example a web page) could reuse the facade unchanged. The facade has its own 10 unit tests. |
| 2 | `Espresso`, `Americano`, `Latte` and `Cappuccino` were four near-identical classes, each repeating `description()` and a `Menu` price lookup with its own hard-coded key. | `BaseDrink` (abstract class) holds the name, `description()` and the `Menu` lookup once. Each drink is a constructor that passes its name, such as `super("Latte")`. | DRY: 26 fewer lines, one place to change how drinks are priced. A new drink is one small class plus a menu entry. `BaseDrinkTest` covers the shared code. |

## How the final code works: request to response

Example: Ana orders a latte with milk, pays $5 cash, and the barista later marks it ready.

**Placing and paying for the order (menu option 2)**

1. `InitCoffeeShop.placeOrder()` asks for the name and passes it to `Order.Builder.customer()` (Builder), which rejects a blank name.
2. For "latte" the console calls `CoffeeShopFacade.makeDrink()` (Facade), which calls `DrinkFactory.create("latte")` (Factory method). It returns a `Latte`, whose price `BaseDrink` looks up in `Menu.getInstance()` (Singleton).
3. For "milk" the console calls `shop.addOn(drink, "milk")`, which wraps the latte in `Milk` (Decorator). `cost()` is now 3.75 + 0.50 and `description()` is "Latte, milk". The drink goes into the builder with `addItem()`.
4. The console asks for the pickup time and notes, shows the total, and builds a `CashPayment` from the cash given (Strategy). If the cash is short it asks for the rest first.
5. `shop.placeOrder(builder, payment)` builds the order (state `Placed`), subscribes `BaristaDisplay` and `CustomerNotifier` (Observer), and calls `order.checkout(payment)`.
6. `checkout()` calls `payment.pay(total())`. The order does not know whether this is cash or card. If payment works, it asks its current state to move on: `Placed.next()` switches the order to `Preparing` (State).
7. `Order.setState()` fires a `status` property change. `BaristaDisplay` prints `[Barista] Order #1: PLACED -> PREPARING`. `CustomerNotifier` ignores it because the order is not ready yet.
8. The facade stores the paid order and returns it. The console prints "Paid with Cash", the change ($0.75) and "Order #1 placed, now preparing."

**Marking it ready (menu option 3)**

9. The console asks for the order number and calls `shop.markNextStep(1)`. The facade finds the order and calls `order.next()`.
10. The current state, `Preparing`, switches the order to `Ready`. The `status` change reaches both listeners: `BaristaDisplay` prints `PREPARING -> READY`, and `CustomerNotifier` prints `[Notify Ana] Your order #1 is ready for pickup!`

The console never talks to the listeners or the states directly; it only asks questions, calls the facade, and prints the result.
