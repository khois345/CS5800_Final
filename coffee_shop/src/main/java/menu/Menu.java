package menu;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Pattern: Singleton.
 * Why: the whole shop must share one menu and one set of prices.
 */
public class Menu {
    private static Menu instance;

    private final Map<String, Double> drinkPrices = new LinkedHashMap<>();
    private final Map<String, Double> addOnPrices = new LinkedHashMap<>();

    private Menu() {
        drinkPrices.put("espresso", 2.50);
        drinkPrices.put("americano", 3.00);
        drinkPrices.put("latte", 3.75);
        drinkPrices.put("cappuccino", 3.50);

        addOnPrices.put("milk", 0.50);
        addOnPrices.put("extra shot", 0.75);
        addOnPrices.put("syrup", 0.60);
    }

    public static synchronized Menu getInstance() {
        if (instance == null) {
            instance = new Menu();
        }
        return instance;
    }

    public Optional<Double> drinkPrice(String drink) {
        return Optional.ofNullable(drinkPrices.get(drink.toLowerCase()));
    }

    public Optional<Double> addOnPrice(String addOn) {
        return Optional.ofNullable(addOnPrices.get(addOn.toLowerCase()));
    }

    public Map<String, Double> drinks() {
        return Collections.unmodifiableMap(drinkPrices);
    }

    public Map<String, Double> addOns() {
        return Collections.unmodifiableMap(addOnPrices);
    }
}
