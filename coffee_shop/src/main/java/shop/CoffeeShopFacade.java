package shop;

import drink.Drink;
import order.Order;
import payment.PaymentStrategy;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Pattern: Facade.
 * Why: the console needs one simple entry point instead of knowing the menu,
 * drink factory, add-on decorators, order builder, listeners and order list.
 */
public class CoffeeShopFacade {
    public Map<String, Double> drinks() {
        throw new RuntimeException("Not implemented yet");
    }

    public Map<String, Double> addOns() {
        throw new RuntimeException("Not implemented yet");
    }

    public Drink makeDrink(String name) {
        throw new RuntimeException("Not implemented yet");
    }

    public Drink addOn(Drink drink, String addOn) {
        throw new RuntimeException("Not implemented yet");
    }

    public Optional<Order> placeOrder(Order.Builder builder, PaymentStrategy payment) {
        throw new RuntimeException("Not implemented yet");
    }

    public Order markNextStep(int orderId) {
        throw new RuntimeException("Not implemented yet");
    }

    public Order cancel(int orderId) {
        throw new RuntimeException("Not implemented yet");
    }

    public List<Order> orders() {
        throw new RuntimeException("Not implemented yet");
    }
}
