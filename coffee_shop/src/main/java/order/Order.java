package order;

import drink.Drink;

import java.util.List;
import java.util.Optional;

/**
 * Pattern: Builder (Order.Builder).
 * Why: an order has a required customer and items plus optional pickup time
 * and notes; callers set only what they know.
 */
public class Order {
    private Order(Builder builder) {
    }

    public double total() {
        throw new RuntimeException("Not implemented yet");
    }

    public int getId() {
        throw new RuntimeException("Not implemented yet");
    }

    public String getCustomer() {
        throw new RuntimeException("Not implemented yet");
    }

    public List<Drink> getItems() {
        throw new RuntimeException("Not implemented yet");
    }

    public Optional<String> getPickupTime() {
        throw new RuntimeException("Not implemented yet");
    }

    public Optional<String> getNotes() {
        throw new RuntimeException("Not implemented yet");
    }

    public static class Builder {
        public Builder customer(String customer) {
            throw new RuntimeException("Not implemented yet");
        }

        public Builder addItem(Drink drink) {
            throw new RuntimeException("Not implemented yet");
        }

        public Builder pickupTime(String pickupTime) {
            throw new RuntimeException("Not implemented yet");
        }

        public Builder notes(String notes) {
            throw new RuntimeException("Not implemented yet");
        }

        public Order build() {
            throw new RuntimeException("Not implemented yet");
        }
    }
}
