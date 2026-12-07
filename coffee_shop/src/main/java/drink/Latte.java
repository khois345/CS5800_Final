package drink;

import menu.Menu;

public class Latte implements Drink {
    @Override
    public String description() {
        return "Latte";
    }

    @Override
    public double cost() {
        return Menu.getInstance().drinkPrice("latte").orElseThrow();
    }
}
