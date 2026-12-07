package drink;

import menu.Menu;

public class Syrup extends AddOn {
    public Syrup(Drink drink) {
        super(drink);
    }

    @Override
    public String description() {
        return drink.description() + ", syrup";
    }

    @Override
    public double cost() {
        return drink.cost() + Menu.getInstance().addOnPrice("syrup").orElseThrow();
    }
}
