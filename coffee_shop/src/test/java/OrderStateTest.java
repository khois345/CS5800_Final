import drink.Espresso;
import order.Order;
import org.junit.jupiter.api.Test;
import payment.CashPayment;

import static org.junit.jupiter.api.Assertions.*;

class OrderStateTest {
    private Order unpaidOrder() {
        return new Order.Builder().customer("Ana").addItem(new Espresso()).build();
    }

    private Order paidOrder() {
        Order order = unpaidOrder();
        order.checkout(new CashPayment(10));
        return order;
    }

    @Test
    void newOrderIsPlaced() {
        assertEquals("PLACED", unpaidOrder().getStatus());
    }

    @Test
    void payingStartsPreparing() {
        assertEquals("PREPARING", paidOrder().getStatus());
    }

    @Test
    void baristaMarksReadyThenPickedUp() {
        Order order = paidOrder();
        order.next();
        assertEquals("READY", order.getStatus());
        order.next();
        assertEquals("PICKED_UP", order.getStatus());
    }

    @Test
    void unpaidOrderCannotStartPreparing() {
        assertThrows(IllegalStateException.class, unpaidOrder()::next);
    }

    @Test
    void pickedUpOrderCannotAdvance() {
        Order order = paidOrder();
        order.next();
        order.next();
        assertThrows(IllegalStateException.class, order::next);
    }

    @Test
    void unpaidOrderCanBeCancelledWithoutRefund() {
        Order order = unpaidOrder();
        order.cancel();
        assertEquals("CANCELLED", order.getStatus());
        assertFalse(order.isRefunded());
    }

    @Test
    void preparingOrderCanBeCancelledWithRefund() {
        Order order = paidOrder();
        order.cancel();
        assertEquals("CANCELLED", order.getStatus());
        assertTrue(order.isRefunded());
    }

    @Test
    void readyOrderCannotBeCancelled() {
        Order order = paidOrder();
        order.next();
        assertThrows(IllegalStateException.class, order::cancel);
    }

    @Test
    void cancelledOrderCannotAdvance() {
        Order order = paidOrder();
        order.cancel();
        assertThrows(IllegalStateException.class, order::next);
    }
}
