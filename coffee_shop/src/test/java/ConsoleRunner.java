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
}
