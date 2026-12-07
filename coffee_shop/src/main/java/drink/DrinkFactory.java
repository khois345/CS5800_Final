package drink;

/**
 * Pattern: Factory method.
 * Why: callers ask for a drink by name and never pick the concrete class;
 * a new drink is one new class plus one case here.
 */
public class DrinkFactory {
    public static Drink create(String type) {
        switch (type.trim().toLowerCase()) {
            case "espresso":
                return new Espresso();
            case "americano":
                return new Americano();
            case "latte":
                return new Latte();
            case "cappuccino":
                return new Cappuccino();
            default:
                throw new IllegalArgumentException("Unknown drink: " + type);
        }
    }
}
