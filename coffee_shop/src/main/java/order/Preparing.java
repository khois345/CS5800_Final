package order;

public class Preparing implements OrderState {
    @Override
    public void next(Order order) {
        order.setState(new Ready());
    }

    @Override
    public void cancel(Order order) {
        throw new RuntimeException("Not implemented yet");
    }

    @Override
    public String name() {
        return "PREPARING";
    }
}
