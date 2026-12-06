import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** UC1 View menu (FR1). */
class UC1ViewMenuAcceptanceTest {
    @Test
    void customerSeesEveryDrinkAndAddOnWithItsPrice() {
        // Given the shop is open
        // When the customer views the menu, then exits
        String screen = ConsoleRunner.run("1\n0\n");

        // Then every drink and add-on is listed with its price
        assertTrue(screen.contains("espresso") && screen.contains("$2.50"));
        assertTrue(screen.contains("americano") && screen.contains("$3.00"));
        assertTrue(screen.contains("latte") && screen.contains("$3.75"));
        assertTrue(screen.contains("cappuccino") && screen.contains("$3.50"));
        assertTrue(screen.contains("milk") && screen.contains("$0.50"));
        assertTrue(screen.contains("extra shot") && screen.contains("$0.75"));
        assertTrue(screen.contains("syrup") && screen.contains("$0.60"));
    }
}
