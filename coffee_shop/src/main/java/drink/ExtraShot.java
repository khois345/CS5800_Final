package drink;

public class ExtraShot extends AddOn {
    public ExtraShot(Drink drink) {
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
