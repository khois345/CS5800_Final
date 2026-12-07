# Part 1: Refactoring summary

Each refactoring was done test first: new tests were written and added to `CompleteTestSuite` (red), then the code was changed until the whole suite passed (green). The 14 acceptance tests did not change, which shows the app behaves the same from the user's side.

| # | Before | After | Benefit |
| --- | --- | --- | --- |
| 1 | `InitCoffeeShop` did everything: menu loop, input, choosing add-ons with an if/else chain, subscribing listeners, paying, storing orders, finding orders by number. | `CoffeeShopFacade` (Facade) owns the shop actions: `makeDrink`, `addOn`, `placeOrder`, `markNextStep`, `cancel`, `orders`. `InitCoffeeShop` only asks questions and prints answers. | Single responsibility: the console no longer knows the menu, the add-on classes, the listeners or the order list. A different front end (for example a web page) could reuse the facade unchanged. The facade has its own 10 unit tests. |
