import drink.Drink;
import drink.Latte;
import order.Order;
import org.junit.jupiter.api.Test;
import payment.CashPayment;
import shop.CoffeeShopFacade;

import static org.junit.jupiter.api.Assertions.*;

class CoffeeShopFacadeTest {
    private final CoffeeShopFacade shop = new CoffeeShopFacade();

    private Order placePaidLatte() {
        Order.Builder builder = new Order.Builder().customer("Ana").addItem(new Latte());
        return shop.placeOrder(builder, new CashPayment(10)).orElseThrow();
    }

    @Test
    void drinksComeFromTheMenu() {
        assertEquals(3.75, shop.drinks().get("latte"), 0.001);
    }

    @Test
    void addOnsComeFromTheMenu() {
        assertEquals(0.50, shop.addOns().get("milk"), 0.001);
    }

    @Test
    void makeDrinkCreatesDrinkByName() {
        assertEquals("Latte", shop.makeDrink("latte").description());
    }

    @Test
    void addOnWrapsDrinkByName() {
        Drink drink = shop.addOn(shop.makeDrink("latte"), "extra shot");
        assertEquals("Latte, extra shot", drink.description());
        assertEquals(4.50, drink.cost(), 0.001);
    }

    @Test
    void unknownAddOnIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> shop.addOn(new Latte(), "cream"));
    }

    @Test
    void paidOrderIsKeptAndPreparing() {
        Order order = placePaidLatte();
        assertEquals("PREPARING", order.getStatus());
        assertTrue(shop.orders().contains(order));
    }

    @Test
    void failedPaymentKeepsNothing() {
        Order.Builder builder = new Order.Builder().customer("Ana").addItem(new Latte());
        assertTrue(shop.placeOrder(builder, new CashPayment(1)).isEmpty());
        assertTrue(shop.orders().isEmpty());
    }

    @Test
    void markNextStepFindsOrderByNumber() {
        Order order = placePaidLatte();
        assertEquals("READY", shop.markNextStep(order.getId()).getStatus());
    }

    @Test
    void cancelFindsOrderByNumber() {
        Order order = placePaidLatte();
        assertEquals("CANCELLED", shop.cancel(order.getId()).getStatus());
    }

    @Test
    void unknownOrderNumberIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> shop.markNextStep(9999));
    }
}
