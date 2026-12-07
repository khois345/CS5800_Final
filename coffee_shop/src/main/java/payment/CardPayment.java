package payment;

public class CardPayment implements PaymentStrategy {
    private final String cardNumber;

    public CardPayment(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    @Override
    public boolean pay(double amount) {
        return cardNumber != null && cardNumber.matches("\\d{16}");
    }

    @Override
    public String name() {
        return "Card ending " + cardNumber.substring(Math.max(0, cardNumber.length() - 4));
    }
}
