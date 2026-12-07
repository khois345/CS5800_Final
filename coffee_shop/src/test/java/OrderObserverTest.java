import drink.Espresso;
import order.Order;
import org.junit.jupiter.api.Test;
import payment.CashPayment;

import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderObserverTest {
    private Order unpaidOrder() {
        return new Order.Builder().customer("Ana").addItem(new Espresso()).build();
    }

    @Test
    void payingNotifiesListener() {
        Order order = unpaidOrder();
        List<String> heard = new ArrayList<>();
        order.addListener(e -> heard.add(e.getOldValue() + "->" + e.getNewValue()));

        order.checkout(new CashPayment(10));

        assertEquals(List.of("PLACED->PREPARING"), heard);
    }

    @Test
    void markingReadyNotifiesListener() {
        Order order = unpaidOrder();
        order.checkout(new CashPayment(10));
        List<String> heard = new ArrayList<>();
        order.addListener(e -> heard.add(e.getOldValue() + "->" + e.getNewValue()));

        order.next();

        assertEquals(List.of("PREPARING->READY"), heard);
    }

    @Test
    void everyListenerIsNotified() {
        Order order = unpaidOrder();
        List<String> heard = new ArrayList<>();
        order.addListener(e -> heard.add("barista"));
        order.addListener(e -> heard.add("customer"));

        order.checkout(new CashPayment(10));

        assertEquals(List.of("barista", "customer"), heard);
    }

    @Test
    void removedListenerHearsNothing() {
        Order order = unpaidOrder();
        List<String> heard = new ArrayList<>();
        PropertyChangeListener listener = e -> heard.add("x");
        order.addListener(listener);
        order.removeListener(listener);

        order.checkout(new CashPayment(10));

        assertTrue(heard.isEmpty());
    }
}
