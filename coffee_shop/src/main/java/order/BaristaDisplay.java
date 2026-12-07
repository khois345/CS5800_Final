package order;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/** Observer: shows every status change on the barista screen. */
public class BaristaDisplay implements PropertyChangeListener {
    @Override
    public void propertyChange(PropertyChangeEvent event) {
        Order order = (Order) event.getSource();
        System.out.println("[Barista] Order #" + order.getId() + ": "
                + event.getOldValue() + " -> " + event.getNewValue());
    }
}
