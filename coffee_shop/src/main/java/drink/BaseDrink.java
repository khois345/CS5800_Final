package drink;

/**
 * Abstract class (is-a): every base drink shares the same code; only the name differs.
 */
public abstract class BaseDrink implements Drink {
    protected BaseDrink(String name) {
    }

    @Override
    public String description() {
        throw new RuntimeException("Not implemented yet");
    }

    @Override
    public double cost() {
        throw new RuntimeException("Not implemented yet");
    }
}
