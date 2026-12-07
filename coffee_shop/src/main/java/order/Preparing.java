package order;

public class Preparing implements OrderState {
    @Override
    public void next(Order order) {
        order.setState(new Ready());
    }

    @Override
    public void cancel(Order order) {
        order.refund();
        order.setState(new Cancelled());
    }

    @Override
    public String name() {
        return "PREPARING";
    }
}
