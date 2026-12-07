package order;

public class Ready implements OrderState {
    @Override
    public void next(Order order) {
        order.setState(new PickedUp());
    }

    @Override
    public void cancel(Order order) {
        throw new RuntimeException("Not implemented yet");
    }

    @Override
    public String name() {
        return "READY";
    }
}
