package order;

public class Placed implements OrderState {
    @Override
    public void next(Order order) {
        if (!order.isPaid()) {
            throw new IllegalStateException("Order must be paid before preparing");
        }
        order.setState(new Preparing());
    }

    @Override
    public String name() {
        return "PLACED";
    }
}
