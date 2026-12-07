# Part 1: Refactoring summary

Each refactoring was done test first: new tests were written and added to `CompleteTestSuite` (red), then the code was changed until the whole suite passed (green). The 14 acceptance tests did not change, which shows the app behaves the same from the user's side.

| # | Before | After | Benefit |
| --- | --- | --- | --- |
| 1 | `InitCoffeeShop` did everything: menu loop, input, choosing add-ons with an if/else chain, subscribing listeners, paying, storing orders, finding orders by number. | `CoffeeShopFacade` (Facade) owns the shop actions: `makeDrink`, `addOn`, `placeOrder`, `markNextStep`, `cancel`, `orders`. `InitCoffeeShop` only asks questions and prints answers. | Single responsibility: the console no longer knows the menu, the add-on classes, the listeners or the order list. A different front end (for example a web page) could reuse the facade unchanged. The facade has its own 10 unit tests. |
| 2 | `Espresso`, `Americano`, `Latte` and `Cappuccino` were four near-identical classes, each repeating `description()` and a `Menu` price lookup with its own hard-coded key. | `BaseDrink` (abstract class) holds the name, `description()` and the `Menu` lookup once. Each drink is a constructor that passes its name, such as `super("Latte")`. | DRY: 26 fewer lines, one place to change how drinks are priced. A new drink is one small class plus a menu entry. `BaseDrinkTest` covers the shared code. |
