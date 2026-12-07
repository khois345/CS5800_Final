package payment;

public class MobilePayment implements PaymentStrategy {
    private final String walletId;

    public MobilePayment(String walletId) {
        this.walletId = walletId;
    }

    @Override
    public boolean pay(double amount) {
        return walletId != null && !walletId.isBlank();
    }

    @Override
    public String name() {
        return "Mobile (" + walletId + ")";
    }
}
