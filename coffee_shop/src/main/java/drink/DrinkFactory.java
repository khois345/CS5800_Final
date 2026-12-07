package drink;

/**
 * Pattern: Factory method.
 * Why: callers ask for a drink by name and never pick the concrete class;
 * a new drink is one new class plus one case here.
 */
public class DrinkFactory {
    public static Drink create(String type) {
        throw new RuntimeException("Not implemented yet");
    }
}
