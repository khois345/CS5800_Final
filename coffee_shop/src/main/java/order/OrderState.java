package order;

/**
 * Pattern: State.
 * Why: what an order may do next depends on its status; each state object
 * decides and switches the order to the next state, so there is no
 * if/else on status anywhere.
 */
public interface OrderState {
    void next(Order order);

    void cancel(Order order);

    String name();
}
