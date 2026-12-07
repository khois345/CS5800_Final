import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** UC7 List orders (FR10). */
class UC7ListOrdersAcceptanceTest {
    @Test
    void baristaSeesEveryOrderWithCustomerStatusTotalAndItems() {
        // Given two placed orders
        int anaId = ConsoleRunner.nextOrderId();
        String anaOrder = "2\nAna\nlatte\nmilk\n\nn\n\n\ncash\n10\n";
        String benOrder = "2\nBen\nespresso\n\nn\n\n\ncard\n4111111111111111\n";

        // When the barista lists orders
        String screen = ConsoleRunner.run(anaOrder + benOrder + "5\n0\n");

        // Then both appear with customer, status, total and items
        assertTrue(screen.contains("#" + anaId + " Ana [PREPARING] $4.25"));
        assertTrue(screen.contains("- Latte, milk"));
        assertTrue(screen.contains("#" + (anaId + 1) + " Ben [PREPARING] $2.50"));
        assertTrue(screen.contains("- Espresso"));
    }
}
