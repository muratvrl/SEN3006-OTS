package observer;

import model.Order;
import model.OrderState;

/**
 * Concrete observer that simulates sending notifications to the customer.
 * In a real system, this could send emails, SMS, or push notifications.
 */
public class CustomerNotifier implements OrderObserver {

    @Override
    public void update(Order order, OrderState oldState, OrderState newState) {
        System.out.println("  [Customer Notification] Dear customer, your order " +
                order.getOrderId() + " status is now " + newState + ".");
    }
}
