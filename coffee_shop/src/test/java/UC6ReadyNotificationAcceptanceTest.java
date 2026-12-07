import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** UC6 Get ready notification (FR9). */
class UC6ReadyNotificationAcceptanceTest {
    @Test
    void baristaDisplayAndCustomerHearWhenOrderIsReady() {
        // Given a paid order with the barista display and customer notifier attached
        int id = ConsoleRunner.nextOrderId();
        String paidLatte = "2\nAna\nlatte\n\nn\n\n\ncash\n5\n";

        // When it becomes Ready
        String screen = ConsoleRunner.run(paidLatte + "3\n" + id + "\n0\n");

        // Then the barista display shows the change and the customer is told it is ready
        assertTrue(screen.contains("[Barista] Order #" + id + ": PREPARING -> READY"));
        assertTrue(screen.contains("[Notify Ana] Your order #" + id + " is ready for pickup!"));
    }
}
