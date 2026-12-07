package payment;

public class CardPayment implements PaymentStrategy {
    private final String cardNumber;

    public CardPayment(String cardNumber) {
        String digits = cardNumber.replace(" ", "");
        if (!digits.matches("\\d{16}")) {
            throw new IllegalArgumentException("Card number must be 16 digits, such as 1111 1111 1111 1111");
        }
        this.cardNumber = digits;
    }

    @Override
    public boolean pay(double amount) {
        return true;
    }

    @Override
    public String name() {
        return "Card ending " + cardNumber.substring(12);
    }
}
