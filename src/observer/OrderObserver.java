package observer;

import model.Order;
import model.OrderState;

/**
 * Observer interface for the Observer Pattern.
 * Classes implementing this interface will be notified
 * whenever an order's state changes successfully.
 */
public interface OrderObserver {

    /**
     * Called when an order's state changes.
     *
     * @param order    the order whose state changed
     * @param oldState the previous state of the order
     * @param newState the new state of the order
     */
    void update(Order order, OrderState oldState, OrderState newState);
}
