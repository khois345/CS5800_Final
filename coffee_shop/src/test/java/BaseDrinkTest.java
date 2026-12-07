import drink.Americano;
import drink.BaseDrink;
import drink.Cappuccino;
import drink.Espresso;
import drink.Latte;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BaseDrinkTest {
    @Test
    void descriptionIsTheName() {
        assertEquals("Espresso", new BaseDrink("Espresso") { }.description());
    }

    @Test
    void costIsTheMenuPriceForTheName() {
        assertEquals(3.50, new BaseDrink("Cappuccino") { }.cost(), 0.001);
    }

    @Test
    void everyDrinkSharesTheBaseClass() {
        assertInstanceOf(BaseDrink.class, new Espresso());
        assertInstanceOf(BaseDrink.class, new Americano());
        assertInstanceOf(BaseDrink.class, new Latte());
        assertInstanceOf(BaseDrink.class, new Cappuccino());
    }
}
