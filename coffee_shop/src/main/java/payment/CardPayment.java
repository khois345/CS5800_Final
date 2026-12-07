package payment;

public class CardPayment implements PaymentStrategy {
    public CardPayment(String cardNumber) {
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
