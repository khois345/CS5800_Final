package drink;

import menu.Menu;

public class Cappuccino implements Drink {
    @Override
    public String description() {
        return "Cappuccino";
    }

    @Override
    public double cost() {
        return Menu.getInstance().drinkPrice("cappuccino").orElseThrow();
    }
}
