package order;

import drink.Drink;
import payment.PaymentStrategy;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Pattern: Builder (Order.Builder) and Observer subject.
 * Why Builder: an order has a required customer and items plus optional
 * pickup time and notes; callers set only what they know.
 * Why Observer: the barista display and the customer notifier both react
 * when the status changes, and the order does not know who is listening.
 * Uses PropertyChangeSupport because java.util.Observable is deprecated.
 */
public class Order {
    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);

    private final int id;
    private final String customer;
    private final List<Drink> items;
    private final String pickupTime;
    private final String notes;
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private OrderState state = new Placed();
    private boolean paid;
    private boolean refunded;

    private Order(Builder builder) {
        this.id = NEXT_ID.getAndIncrement();
        this.customer = builder.customer;
        this.items = new ArrayList<>(builder.items);
        this.pickupTime = builder.pickupTime;
        this.notes = builder.notes;
    }

    public void addListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void removeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }

    public double total() {
        double sum = 0;
        for (Drink item : items) {
            sum += item.cost();
        }
        return sum;
    }

    public boolean checkout(PaymentStrategy payment) {
        if (paid) {
            throw new IllegalStateException("Order #" + id + " is already paid");
        }
        paid = payment.pay(total());
        if (paid) {
            state.next(this);
        }
        return paid;
    }

    public void next() {
        state.next(this);
    }

    public void cancel() {
        state.cancel(this);
    }

    void refund() {
        refunded = true;
    }

    void setState(OrderState newState) {
        OrderState old = state;
        state = newState;
        support.firePropertyChange("status", old.name(), newState.name());
    }

    public String getStatus() {
        return state.name();
    }

    public boolean isPaid() {
        return paid;
    }

    public boolean isRefunded() {
        return refunded;
    }

    public int getId() {
        return id;
    }

    public String getCustomer() {
        return customer;
    }

    public List<Drink> getItems() {
        return Collections.unmodifiableList(items);
    }

    public Optional<String> getPickupTime() {
        return Optional.ofNullable(pickupTime);
    }

    public Optional<String> getNotes() {
        return Optional.ofNullable(notes);
    }

    public static class Builder {
        private String customer;
        private final List<Drink> items = new ArrayList<>();
        private String pickupTime;
        private String notes;

        public Builder customer(String customer) {
            if (customer == null || customer.isBlank()) {
                throw new IllegalArgumentException("Customer name is required");
            }
            this.customer = customer;
            return this;
        }

        public Builder addItem(Drink drink) {
            items.add(drink);
            return this;
        }

        public Builder pickupTime(String pickupTime) {
            // 12-hour clock with am/pm: 8am, 9:30pm, 9:30 am
            if (!pickupTime.matches("(?i)(1[0-2]|[1-9])(:[0-5]\\d)? ?(am|pm)")) {
                throw new IllegalArgumentException("Pickup time must look like 8am or 9:30pm");
            }
            this.pickupTime = pickupTime;
            return this;
        }

        public Builder notes(String notes) {
            this.notes = notes;
            return this;
        }

        public Order build() {
            if (customer == null || customer.isBlank()) {
                throw new IllegalStateException("Customer name is required");
            }
            if (items.isEmpty()) {
                throw new IllegalStateException("Order needs at least one drink");
            }
            return new Order(this);
        }
    }
}
