package drink;

import menu.Menu;

public class Espresso implements Drink {
    @Override
    public String description() {
        return "Espresso";
    }

    @Override
    public double cost() {
        return Menu.getInstance().drinkPrice("espresso").orElseThrow();
    }
}
