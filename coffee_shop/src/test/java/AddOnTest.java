import drink.Drink;
import drink.Espresso;
import drink.ExtraShot;
import drink.Milk;
import drink.Syrup;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AddOnTest {
    @Test
    void addOnAddsItsPrice() {
        Drink drink = new Milk(new Espresso());
        assertEquals(3.00, drink.cost(), 0.001);
    }

    @Test
    void addOnsStack() {
        Drink drink = new Syrup(new ExtraShot(new Milk(new Espresso())));
        assertEquals(2.50 + 0.50 + 0.75 + 0.60, drink.cost(), 0.001);
    }

    @Test
    void descriptionListsEveryAddOnInOrder() {
        Drink drink = new ExtraShot(new Milk(new Espresso()));
        assertEquals("Espresso, milk, extra shot", drink.description());
    }

    @Test
    void sameAddOnCanBeAddedTwice() {
        Drink drink = new ExtraShot(new ExtraShot(new Espresso()));
        assertEquals(4.00, drink.cost(), 0.001);
    }
}
