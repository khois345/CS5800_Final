package payment;

public class CashPayment implements PaymentStrategy {
    public CashPayment(double tendered) {
    }

    @Override
    public boolean pay(double amount) {
        throw new RuntimeException("Not implemented yet");
    }

    public double change() {
        throw new RuntimeException("Not implemented yet");
    }

    @Override
    public String name() {
        throw new RuntimeException("Not implemented yet");
    }
}
