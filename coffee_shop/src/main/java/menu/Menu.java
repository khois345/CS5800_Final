package menu;

import java.util.Map;
import java.util.Optional;

/**
 * Pattern: Singleton.
 * Why: the whole shop must share one menu and one set of prices.
 */
public class Menu {
    private Menu() {
    }

    public static Menu getInstance() {
        throw new RuntimeException("Not implemented yet");
    }

    public Optional<Double> drinkPrice(String drink) {
        throw new RuntimeException("Not implemented yet");
    }

    public Optional<Double> addOnPrice(String addOn) {
        throw new RuntimeException("Not implemented yet");
    }

    public Map<String, Double> drinks() {
        throw new RuntimeException("Not implemented yet");
    }

    public Map<String, Double> addOns() {
        throw new RuntimeException("Not implemented yet");
    }
}
