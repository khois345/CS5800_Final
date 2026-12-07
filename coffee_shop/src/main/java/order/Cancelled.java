package order;

public class Cancelled implements OrderState {
    @Override
    public void next(Order order) {
        throw new RuntimeException("Not implemented yet");
    }

    @Override
    public void cancel(Order order) {
        throw new RuntimeException("Not implemented yet");
    }

    @Override
    public String name() {
        throw new RuntimeException("Not implemented yet");
    }
}
