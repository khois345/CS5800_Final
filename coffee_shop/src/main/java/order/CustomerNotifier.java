package order;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * Pattern: Observer (listener).
 * Why: the customer is told when the order is Ready; more listeners can be added without changing Order.
 */
public class CustomerNotifier implements PropertyChangeListener {
    @Override
    public void propertyChange(PropertyChangeEvent event) {
        if ("READY".equals(event.getNewValue())) {
            Order order = (Order) event.getSource();
            System.out.println("[Notify " + order.getCustomer() + "] Your order #"
                    + order.getId() + " is ready for pickup!");
        }
    }
}
