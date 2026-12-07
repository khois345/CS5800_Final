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
    void shortCashAsksForMoreUntilCovered() {
        // Given a $3.75 order
        // When the customer gives $1.00 cash, then $2.00, then $2.00
        String screen = ConsoleRunner.run(LATTE_ORDER + "cash\n1\n2\n2\n0\n");

        // Then they are asked for more until the total is covered, and get change
        assertTrue(screen.contains("Insert $2.75 more"));
        assertTrue(screen.contains("Insert $0.75 more"));
        assertTrue(screen.contains("Change: $1.25"));
        assertTrue(screen.contains("placed"));
    }

    @Test
    void invalidCardShowsErrorAndAsksAgain() {
        // Given a $3.75 order
        // When the customer enters an invalid card number, then a valid one with spaces
        String screen = ConsoleRunner.run(LATTE_ORDER + "card\n4111\n1111 1111 1111 1111\n0\n");

        // Then an error is shown and they are asked again
        assertTrue(screen.contains("Error: Card number must be 16 digits"));
        assertTrue(screen.contains("Paid with Card ending 1111"));
        assertTrue(screen.contains("placed"));
    }

    @Test
    void unknownPaymentMethodAsksAgain() {
        // Given a $3.75 order
        // When the customer types a method other than cash or card, then cash
        String screen = ConsoleRunner.run(LATTE_ORDER + "bitcoin\ncash\n5\n0\n");

        // Then an error is shown and the method is asked again
        assertTrue(screen.contains("Error: Please type cash or card"));
        assertTrue(screen.contains("placed"));
    }

    @Test
    void invalidCashAmountAsksAgain() {
        // Given a $3.75 order paid in cash
        // When the customer types abc, then -5, then 5
        String screen = ConsoleRunner.run(LATTE_ORDER + "cash\nabc\n-5\n5\n0\n");

        // Then an error is shown each time and the amount is asked again
        assertTrue(screen.contains("Error: Please enter a positive amount, such as 5 or 2.50"));
        assertTrue(screen.contains("Change: $1.25"));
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
