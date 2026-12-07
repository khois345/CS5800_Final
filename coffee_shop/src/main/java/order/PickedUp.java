package order;

public class PickedUp implements OrderState {
    @Override
    public void next(Order order) {
        throw new IllegalStateException("Order already picked up");
    }

    @Override
    public void cancel(Order order) {
        throw new RuntimeException("Not implemented yet");
    }

    @Override
    public String name() {
        return "PICKED_UP";
    }
}
