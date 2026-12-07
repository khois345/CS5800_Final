package order;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * Pattern: Observer (listener).
 * Why: the barista screen reacts to every status change without the order knowing it exists.
 */
public class BaristaDisplay implements PropertyChangeListener {
    @Override
    public void propertyChange(PropertyChangeEvent event) {
        Order order = (Order) event.getSource();
        System.out.println("[Barista] Order #" + order.getId() + ": "
                + event.getOldValue() + " -> " + event.getNewValue());
    }
}
