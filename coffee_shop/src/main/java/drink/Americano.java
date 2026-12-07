package drink;

import menu.Menu;

public class Americano implements Drink {
    @Override
    public String description() {
        return "Americano";
    }

    @Override
    public double cost() {
        return Menu.getInstance().drinkPrice("americano").orElseThrow();
    }
}
