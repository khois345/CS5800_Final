package drink;

import menu.Menu;

/**
 * Abstract class (is-a): every base drink shares the same code; only the name differs.
 * The price is looked up in the Menu by name, so a new drink is one line plus a menu entry.
 */
public abstract class BaseDrink implements Drink {
    private final String name;

    protected BaseDrink(String name) {
        this.name = name;
    }

    @Override
    public String description() {
        return name;
    }

    @Override
    public double cost() {
        return Menu.getInstance().drinkPrice(name).orElseThrow();
    }
}
