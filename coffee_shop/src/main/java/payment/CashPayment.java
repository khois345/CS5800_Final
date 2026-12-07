package payment;

public class CashPayment implements PaymentStrategy {
    private final double tendered;
    private double change;

    public CashPayment(double tendered) {
        this.tendered = tendered;
    }

    @Override
    public boolean pay(double amount) {
        if (tendered < amount) {
            return false;
        }
        change = tendered - amount;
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
