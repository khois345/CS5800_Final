package order;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/** Observer: tells the customer only when their order is ready. */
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
