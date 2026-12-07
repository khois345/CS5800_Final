package drink;

import menu.Menu;

public class ExtraShot extends AddOn {
    public ExtraShot(Drink drink) {
        super(drink);
    }

    @Override
    public String description() {
        return drink.description() + ", extra shot";
    }

    @Override
    public double cost() {
        return drink.cost() + Menu.getInstance().addOnPrice("extra shot").orElseThrow();
    }
}
