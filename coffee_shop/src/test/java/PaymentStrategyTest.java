import drink.Espresso;
import order.Order;
import org.junit.jupiter.api.Test;
import payment.CardPayment;
import payment.CashPayment;
import payment.MobilePayment;

import static org.junit.jupiter.api.Assertions.*;

class PaymentStrategyTest {
    @Test
    void cashCoversAmountAndGivesChange() {
        CashPayment cash = new CashPayment(5.00);
        assertTrue(cash.pay(3.75));
        assertEquals(1.25, cash.change(), 0.001);
    }

    @Test
    void cashShortFails() {
        assertFalse(new CashPayment(1.00).pay(3.75));
    }

    @Test
    void cardNeeds16Digits() {
        assertTrue(new CardPayment("4111111111111111").pay(3.75));
        assertFalse(new CardPayment("4111").pay(3.75));
    }

    @Test
    void mobileNeedsWalletId() {
        assertTrue(new MobilePayment("ana-wallet").pay(3.75));
        assertFalse(new MobilePayment(" ").pay(3.75));
    }

    @Test
    void checkoutUsesChosenStrategy() {
        Order order = new Order.Builder().customer("Ana").addItem(new Espresso()).build();
        assertTrue(order.checkout(new CardPayment("4111111111111111")));
        assertTrue(order.isPaid());
    }

    @Test
    void cannotPayTwice() {
        Order order = new Order.Builder().customer("Ana").addItem(new Espresso()).build();
        order.checkout(new CashPayment(10));
        assertThrows(IllegalStateException.class, () -> order.checkout(new CashPayment(10)));
    }
}
