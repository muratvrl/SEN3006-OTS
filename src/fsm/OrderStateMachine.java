package fsm;

import model.OrderEvent;
import model.OrderState;

import java.util.HashMap;
import java.util.Map;

/**
 * Implements the Finite State Machine that controls valid order transitions.
 * The transition table maps (currentState, event) pairs to the next valid state.
 * Any transition not explicitly defined in the table is considered invalid.
 */
public class OrderStateMachine {

    private final Map<String, OrderState> transitionTable;

    public OrderStateMachine() {
        transitionTable = new HashMap<>();

        // Normal forward transitions
        addTransition(OrderState.CREATED, OrderEvent.PAY_ORDER, OrderState.PAID);
        addTransition(OrderState.PAID, OrderEvent.PREPARE_ORDER, OrderState.PREPARING);
        addTransition(OrderState.PREPARING, OrderEvent.SHIP_ORDER, OrderState.SHIPPED);
        addTransition(OrderState.SHIPPED, OrderEvent.DELIVER_ORDER, OrderState.DELIVERED);

        // Cancellation transitions
        addTransition(OrderState.CREATED, OrderEvent.CANCEL_ORDER, OrderState.CANCELLED);
        addTransition(OrderState.PAID, OrderEvent.CANCEL_ORDER, OrderState.CANCELLED);
        addTransition(OrderState.PREPARING, OrderEvent.CANCEL_ORDER, OrderState.CANCELLED);
    }

    /**
     * Adds a valid transition to the FSM transition table.
     */
    private void addTransition(OrderState from, OrderEvent event, OrderState to) {
        String key = buildKey(from, event);
        transitionTable.put(key, to);
    }

    /**
     * Returns the next valid state for the given current state and event.
     *
     * @param currentState the current state of the order
     * @param event        the event to apply
     * @return the next valid state
     * @throws InvalidTransitionException if the transition is not valid
     */
    public OrderState getNextState(OrderState currentState, OrderEvent event)
            throws InvalidTransitionException {

        String key = buildKey(currentState, event);
        OrderState nextState = transitionTable.get(key);

        if (nextState == null) {
            throw new InvalidTransitionException(currentState, event);
        }

        return nextState;
    }

    /**
     * Builds a unique key for the transition table lookup.
     */
    private String buildKey(OrderState state, OrderEvent event) {
        return state.name() + "_" + event.name();
    }
}
