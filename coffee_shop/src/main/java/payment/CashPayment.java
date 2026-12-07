package payment;

public class CashPayment implements PaymentStrategy {
    private final double tendered;
    private double change;

    public CashPayment(double tendered) {
        this.tendered = tendered;
    }

    @Override
    public boolean pay(double amount) {
        long tenderedCents = Math.round(tendered * 100);
        long amountCents = Math.round(amount * 100);
        if (tenderedCents < amountCents) {
            return false;
        }
        change = (tenderedCents - amountCents) / 100.0;
        return true;
    }

    public double change() {
        return change;
    }

    @Override
    public String name() {
        return "Cash";
    }
}
