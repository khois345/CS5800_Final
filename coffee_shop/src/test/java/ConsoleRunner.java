import drink.Espresso;
import order.Order;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;

/** Runs the console app with typed input and returns everything it printed. */
class ConsoleRunner {
    static String run(String typedInput) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream printed = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(typedInput.getBytes()));
            System.setOut(new PrintStream(printed));
            InitCoffeeShop.main(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        return printed.toString();
    }

    /** The number the next order will get (order numbers keep counting across tests). */
    static int nextOrderId() {
        return new Order.Builder().customer("probe").addItem(new Espresso()).build().getId() + 1;
    }
}
