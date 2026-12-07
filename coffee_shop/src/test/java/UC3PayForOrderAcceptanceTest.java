import drink.Latte;
import order.Order;
import org.junit.jupiter.api.Test;
import payment.CashPayment;

import static org.junit.jupiter.api.Assertions.*;

/** UC3 Pay for order (FR6, FR7). */
class UC3PayForOrderAcceptanceTest {
    private static final String LATTE_ORDER = "2\nAna\nlatte\n\nn\n\n\n";

    @Test
    void cashPaymentGivesChangeAndStartsPreparing() {
        // Given a $3.75 order
        // When the customer pays $5.00 cash
        String screen = ConsoleRunner.run(LATTE_ORDER + "cash\n5\n0\n");

        // Then payment succeeds, change is $1.25, and the order is Preparing
        assertTrue(screen.contains("Paid with Cash"));
        assertTrue(screen.contains("Change: $1.25"));
        assertTrue(screen.contains("now preparing"));
    }

    @Test
    void shortCashOrInvalidCardFailsAndOrderIsNotKept() {
        // Given a $3.75 order
        // When the customer pays $1.00 cash, or with an invalid card
        String shortCash = ConsoleRunner.run(LATTE_ORDER + "cash\n1\n0\n");
        String badCard = ConsoleRunner.run(LATTE_ORDER + "card\n4111\n0\n");

        // Then payment fails and the order is not kept
        assertTrue(shortCash.contains("Payment failed"));
        assertFalse(shortCash.contains("placed"));
        assertTrue(badCard.contains("Payment failed"));
        assertFalse(badCard.contains("placed"));
    }

    @Test
    void paidOrderCannotBePaidAgain() {
        // Given a paid order
        Order order = new Order.Builder().customer("Ana").addItem(new Latte()).build();
        order.checkout(new CashPayment(5));

        // When payment is attempted again, then it is rejected
        assertThrows(IllegalStateException.class, () -> order.checkout(new CashPayment(5)));
    }
}
