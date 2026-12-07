import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** UC5 Cancel order (FR8). */
class UC5CancelOrderAcceptanceTest {
    private static final String PAID_LATTE = "2\nAna\nlatte\n\nn\n\n\ncash\n5\n";

    @Test
    void preparingOrderIsCancelledAndRefunded() {
        // Given a paid order being prepared
        int id = ConsoleRunner.nextOrderId();

        // When the customer cancels
        String screen = ConsoleRunner.run(PAID_LATTE + "4\n" + id + "\n0\n");

        // Then its status is Cancelled and it is refunded
        assertTrue(screen.contains("Order #" + id + " is now CANCELLED"));
        assertTrue(screen.contains("Refunded $3.75"));
    }

    @Test
    void readyOrPickedUpOrderCannotBeCancelled() {
        // Given a ready order, and a picked-up order
        int readyId = ConsoleRunner.nextOrderId();
        String ready = ConsoleRunner.run(PAID_LATTE + "3\n" + readyId + "\n4\n" + readyId + "\n0\n");
        int pickedUpId = ConsoleRunner.nextOrderId();
        String mark = "3\n" + pickedUpId + "\n";
        String pickedUp = ConsoleRunner.run(PAID_LATTE + mark + mark + "4\n" + pickedUpId + "\n0\n");

        // When the customer cancels, then it is refused
        assertTrue(ready.contains("Error: Order is ready, cannot cancel"));
        assertTrue(pickedUp.contains("Error: Order already picked up"));
    }
}
