package drink;

public class Syrup extends AddOn {
    public Syrup(Drink drink) {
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
