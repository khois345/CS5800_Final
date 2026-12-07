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
    void orderWithoutCustomerNameIsRejected() {
        // Given no customer name
        // When the order is built
        String screen = ConsoleRunner.run("2\n\nlatte\n\nn\n\n\n0\n");

        // Then it is rejected
        assertTrue(screen.contains("Customer name is required"));
        assertFalse(screen.contains("placed"));
    }

    @Test
    void unknownDrinkShowsErrorAndAddsNothing() {
        // Given an unknown drink name
        // When it is chosen
        String screen = ConsoleRunner.run("2\nAna\ntea\n0\n");

        // Then an error is shown and nothing is added
        assertTrue(screen.contains("Unknown drink: tea"));
        assertFalse(screen.contains("Added:"));
    }
}
