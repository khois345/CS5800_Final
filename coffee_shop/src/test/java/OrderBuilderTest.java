import drink.Espresso;
import drink.Latte;
import order.Order;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderBuilderTest {
    @Test
    void buildsOrderWithRequiredFieldsOnly() {
        Order order = new Order.Builder().customer("Ana").addItem(new Espresso()).build();

        assertEquals("Ana", order.getCustomer());
        assertTrue(order.getPickupTime().isEmpty());
        assertTrue(order.getNotes().isEmpty());
    }

    @Test
    void keepsOptionalFields() {
        Order order = new Order.Builder().customer("Ana").addItem(new Espresso())
                .pickupTime("9:30 am").notes("extra hot").build();

        assertEquals("9:30 am", order.getPickupTime().orElseThrow());
        assertEquals("extra hot", order.getNotes().orElseThrow());
    }

    @Test
    void totalSumsAllItems() {
        Order order = new Order.Builder().customer("Ana")
                .addItem(new Espresso()).addItem(new Latte()).build();

        assertEquals(6.25, order.total(), 0.001);
    }

    @Test
    void pickupTimeWithoutAmPmIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Order.Builder().pickupTime("9:30"));
    }

    @Test
    void blankCustomerIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Order.Builder().customer("  "));
    }

    @Test
    void missingCustomerFails() {
        Order.Builder builder = new Order.Builder().addItem(new Espresso());
        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void emptyOrderFails() {
        Order.Builder builder = new Order.Builder().customer("Ana");
        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void eachOrderGetsNewId() {
        Order first = new Order.Builder().customer("Ana").addItem(new Espresso()).build();
        Order second = new Order.Builder().customer("Ben").addItem(new Espresso()).build();
        assertNotEquals(first.getId(), second.getId());
    }
}
