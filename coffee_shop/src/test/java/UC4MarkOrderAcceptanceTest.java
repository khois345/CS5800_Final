import drink.Latte;
import order.Order;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** UC4 Mark order ready / picked up (FR7). */
class UC4MarkOrderAcceptanceTest {
    private static final String PAID_LATTE = "2\nAna\nlatte\n\nn\n\n\ncash\n5\n";

    @Test
    void baristaMarksPaidOrderReadyThenPickedUp() {
        // Given a paid order (Preparing)
        int id = ConsoleRunner.nextOrderId();

        // When the barista marks it, then marks it again
        String screen = ConsoleRunner.run(PAID_LATTE + "3\n" + id + "\n3\n" + id + "\n0\n");

        // Then it is Ready, then Picked up
        assertTrue(screen.contains("Order #" + id + " is now READY"));
        assertTrue(screen.contains("Order #" + id + " is now PICKED_UP"));
    }

    @Test
    void unpaidOrderCannotBeStarted() {
        // Given an unpaid order
        Order order = new Order.Builder().customer("Ana").addItem(new Latte()).build();

        // When the barista tries to start it, then it is refused
        assertThrows(IllegalStateException.class, order::next);
    }

    @Test
    void pickedUpOrderCannotBeMarkedAgain() {
        // Given a picked-up order
        int id = ConsoleRunner.nextOrderId();
        String mark = "3\n" + id + "\n";

        // When the barista marks it again
        String screen = ConsoleRunner.run(PAID_LATTE + mark + mark + mark + "0\n");

        // Then it is refused
        assertTrue(screen.contains("Error: Order already picked up"));
    }

    @Test
    void invalidOrderNumberAsksAgain() {
        // Given a paid order
        int id = ConsoleRunner.nextOrderId();

        // When the barista types abc, then 9999, then the real number
        String screen = ConsoleRunner.run(PAID_LATTE + "3\nabc\n9999\n" + id + "\n0\n");

        // Then an error is shown each time and the number is asked again
        assertTrue(screen.contains("Error: Please enter an order number, such as 1"));
        assertTrue(screen.contains("Error: No order #9999"));
        assertTrue(screen.contains("Order #" + id + " is now READY"));
    }
}
