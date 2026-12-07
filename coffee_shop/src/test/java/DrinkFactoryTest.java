import drink.Cappuccino;
import drink.Drink;
import drink.DrinkFactory;
import drink.Latte;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DrinkFactoryTest {
    @Test
    void createsLatteFromName() {
        assertInstanceOf(Latte.class, DrinkFactory.create("latte"));
    }

    @Test
    void ignoresCaseAndSpaces() {
        assertInstanceOf(Cappuccino.class, DrinkFactory.create("  CAPPUCCINO "));
    }

    @Test
    void createdDrinkUsesMenuPrice() {
        Drink espresso = DrinkFactory.create("espresso");
        assertEquals(2.50, espresso.cost(), 0.001);
    }

    @Test
    void unknownDrinkThrows() {
        assertThrows(IllegalArgumentException.class, () -> DrinkFactory.create("tea"));
    }
}
