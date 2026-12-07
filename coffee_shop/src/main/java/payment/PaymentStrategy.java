package payment;

/**
 * Pattern: Strategy.
 * Why: the customer picks how to pay at checkout; Order.checkout() works with
 * any payment method without knowing which one it is.
 */
public interface PaymentStrategy {
    boolean pay(double amount);

    String name();
}
