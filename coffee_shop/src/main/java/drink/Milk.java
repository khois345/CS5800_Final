package drink;

import menu.Menu;

public class Milk extends AddOn {
    public Milk(Drink drink) {
        super(drink);
    }

    @Override
    public String description() {
        return drink.description() + ", milk";
    }

    @Override
    public double cost() {
        return drink.cost() + Menu.getInstance().addOnPrice("milk").orElseThrow();
    }
}
