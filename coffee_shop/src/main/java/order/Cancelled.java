package order;

public class Cancelled implements OrderState {
    @Override
    public void next(Order order) {
        throw new IllegalStateException("Order was cancelled");
    }

    @Override
    public void cancel(Order order) {
        throw new IllegalStateException("Order already cancelled");
    }

    @Override
    public String name() {
        return "CANCELLED";
    }
}
