package fsm;

import model.OrderEvent;
import model.OrderState;

/**
 * Custom exception thrown when an invalid state transition is attempted.
 * This provides a clean error-handling mechanism for the FSM.
 */
public class InvalidTransitionException extends Exception {

    private final OrderState currentState;
    private final OrderEvent event;

    public InvalidTransitionException(OrderState currentState, OrderEvent event) {
        super("Invalid transition: " + currentState + " cannot be changed using " + event + ".");
        this.currentState = currentState;
        this.event = event;
    }

    public OrderState getCurrentState() {
        return currentState;
    }

    public OrderEvent getEvent() {
        return event;
    }
}
