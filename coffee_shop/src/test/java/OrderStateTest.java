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
}
