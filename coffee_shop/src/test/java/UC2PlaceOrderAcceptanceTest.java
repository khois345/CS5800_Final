import order.Order;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** UC2 Place order (FR2-FR5). */
class UC2PlaceOrderAcceptanceTest {
    @Test
    void latteWithMilkAndExtraShotCostsFiveDollars() {
        // Given a customer who wants a latte with milk and an extra shot
        // When the order is placed (name, drink, add-ons, no more drinks, no pickup time, no notes, pay cash)
        String screen = ConsoleRunner.run("2\nAna\nlatte\nmilk\nextra shot\n\nn\n\n\ncash\n10\n0\n");

        // Then the item reads "Latte, milk, extra shot" and the total is $5.00
        assertTrue(screen.contains("Latte, milk, extra shot"));
        assertTrue(screen.contains("Total: $5.00"));
    }

    @Test
    void orderWithNoDrinksIsRejected() {
        // Given an order with no drinks
        Order.Builder builder = new Order.Builder().customer("Ana");

        // When it is built, then it is rejected
        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void blankCustomerNameShowsErrorAndAsksAgain() {
        // Given a blank customer name
        // When it is entered, then a real name is typed
        String screen = ConsoleRunner.run("2\n\nAna\nlatte\n\nn\n\n\ncash\n10\n0\n");

        // Then an error is shown and the name is asked again
        assertTrue(screen.contains("Error: Customer name is required"));
        assertTrue(screen.contains("placed"));
    }

    @Test
    void anotherDrinkAnswerOtherThanYOrNAsksAgain() {
        // Given an answer other than y or n
        // When it is entered, then n is typed
        String screen = ConsoleRunner.run("2\nAna\nlatte\n\nmaybe\nn\n\n\ncash\n10\n0\n");

        // Then an error is shown and the question is asked again
        assertTrue(screen.contains("Error: Please type y or n"));
        assertTrue(screen.contains("placed"));
    }

    @Test
    void unknownDrinkShowsErrorAndAsksAgain() {
        // Given an unknown drink name
        // When it is chosen, then a valid one is typed
        String screen = ConsoleRunner.run("2\nAna\ntea\nlatte\n\nn\n\n\ncash\n10\n0\n");

        // Then an error is shown and the customer is asked again
        assertTrue(screen.contains("Unknown drink: tea"));
        assertTrue(screen.contains("Added: Latte"));
    }

    @Test
    void pickupTimeWithoutAmPmShowsErrorAndAsksAgain() {
        // Given a pickup time without am/pm
        // When it is entered, then a valid one is typed
        String screen = ConsoleRunner.run("2\nAna\nlatte\n\nn\n25:00\n9:30pm\n\ncash\n10\n0\n");

        // Then an error is shown and the customer is asked again
        assertTrue(screen.contains("Error: Pickup time must look like 8am or 9:30pm"));
        assertTrue(screen.contains("placed"));
    }
}
