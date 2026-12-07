package drink;

public class Milk extends AddOn {
    public Milk(Drink drink) {
        super(drink);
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
