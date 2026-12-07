package payment;

public class MobilePayment implements PaymentStrategy {
    public MobilePayment(String walletId) {
    }

    @Override
    public boolean pay(double amount) {
        throw new RuntimeException("Not implemented yet");
    }

    @Override
    public String name() {
        throw new RuntimeException("Not implemented yet");
    }
}
