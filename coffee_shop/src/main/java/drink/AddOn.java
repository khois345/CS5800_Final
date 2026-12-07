package drink;

/**
 * Pattern: Decorator.
 * Why: add-ons stack on a drink at run time without a subclass for every
 * combination (avoids class explosion). The wrapped drink is aggregated:
 * it is created outside and passed into the constructor.
 */
public abstract class AddOn implements Drink {
    protected final Drink drink;

    protected AddOn(Drink drink) {
        this.drink = drink;
    }
}
