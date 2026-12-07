package order;

public class Ready implements OrderState {
    @Override
    public void next(Order order) {
        order.setState(new PickedUp());
    }

    @Override
    public String name() {
        return "READY";
    }
}
