package observer;

import model.Order;
import model.OrderState;

/**
 * Concrete observer that logs state transitions for administrative purposes.
 * In a real system, this could write to a log file or monitoring dashboard.
 */
public class AdminLogger implements OrderObserver {

    @Override
    public void update(Order order, OrderState oldState, OrderState newState) {
        System.out.println("  [Admin Log] Order " + order.getOrderId() +
                " changed from " + oldState + " to " + newState + ".");
    }
}
