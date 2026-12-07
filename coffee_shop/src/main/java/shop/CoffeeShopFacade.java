package shop;

import drink.Drink;
import drink.DrinkFactory;
import drink.ExtraShot;
import drink.Milk;
import drink.Syrup;
import menu.Menu;
import order.BaristaDisplay;
import order.CustomerNotifier;
import order.Order;
import payment.PaymentStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Pattern: Facade.
 * Why: the console needs one simple entry point instead of knowing the menu,
 * drink factory, add-on decorators, order builder, listeners and order list.
 * The order list is composition (created here); the menu is the shared Singleton.
 */
public class CoffeeShopFacade {
    private final Menu menu = Menu.getInstance();
    private final List<Order> orders = new ArrayList<>();

    public Map<String, Double> drinks() {
        return menu.drinks();
    }

    public Map<String, Double> addOns() {
        return menu.addOns();
    }

    public Drink makeDrink(String name) {
        return DrinkFactory.create(name);
    }

    public Drink addOn(Drink drink, String addOn) {
        switch (addOn.trim().toLowerCase()) {
            case "milk":
                return new Milk(drink);
            case "extra shot":
                return new ExtraShot(drink);
            case "syrup":
                return new Syrup(drink);
            default:
                throw new IllegalArgumentException("Unknown add-on: " + addOn);
        }
    }

    /** Builds the order, subscribes the listeners, pays, and keeps the order only if paid. */
    public Optional<Order> placeOrder(Order.Builder builder, PaymentStrategy payment) {
        Order order = builder.build();
        order.addListener(new BaristaDisplay());
        order.addListener(new CustomerNotifier());
        if (!order.checkout(payment)) {
            return Optional.empty();
        }
        orders.add(order);
        return Optional.of(order);
    }

    public Order markNextStep(int orderId) {
        Order order = find(orderId);
        order.next();
        return order;
    }

    public Order cancel(int orderId) {
        Order order = find(orderId);
        order.cancel();
        return order;
    }

    public List<Order> orders() {
        return Collections.unmodifiableList(orders);
    }

    private Order find(int orderId) {
        for (Order order : orders) {
            if (order.getId() == orderId) {
                return order;
            }
        }
        throw new IllegalArgumentException("No order #" + orderId);
    }
}
