package order;

public class Ready implements OrderState {
    @Override
    public void next(Order order) {
        order.setState(new PickedUp());
    }

    @Override
    public void cancel(Order order) {
        throw new IllegalStateException("Order is ready, cannot cancel");
    }

    @Override
    public String name() {
        return "READY";
    }
}
