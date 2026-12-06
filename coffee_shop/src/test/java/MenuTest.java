import menu.Menu;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MenuTest {
    @Test
    void getInstanceAlwaysReturnsSameMenu() {
        assertSame(Menu.getInstance(), Menu.getInstance());
    }

    @Test
    void knownDrinkHasPrice() {
        assertEquals(3.75, Menu.getInstance().drinkPrice("Latte").orElseThrow(), 0.001);
    }

    @Test
    void unknownDrinkIsEmpty() {
        assertTrue(Menu.getInstance().drinkPrice("tea").isEmpty());
    }

    @Test
    void menuCannotBeModified() {
        assertThrows(UnsupportedOperationException.class,
                () -> Menu.getInstance().drinks().put("tea", 1.0));
    }
}
