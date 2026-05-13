package observer;

import model.Order;
import model.OrderState;

import java.util.HashMap;
import java.util.Map;

/**
 * Concrete observer that tracks simple statistics about order state transitions.
 * Maintains a count of how many orders have moved to each state.
 */
public class StatisticsObserver implements OrderObserver {

    private final Map<OrderState, Integer> stateCounters;

    public StatisticsObserver() {
        stateCounters = new HashMap<>();
        for (OrderState state : OrderState.values()) {
            stateCounters.put(state, 0);
        }
    }

    @Override
    public void update(Order order, OrderState oldState, OrderState newState) {
        stateCounters.put(newState, stateCounters.get(newState) + 1);
        System.out.println("  [Statistics] Order moved to " + newState +
                ". Total orders in " + newState + ": " + stateCounters.get(newState) + ".");
    }

    /**
     * Prints a summary of all collected statistics.
     */
    public void printSummary() {
        System.out.println("\n--- Statistics Summary ---");
        for (OrderState state : OrderState.values()) {
            int count = stateCounters.get(state);
            if (count > 0) {
                System.out.println("  " + state + ": " + count + " transition(s)");
            }
        }
        System.out.println("--------------------------");
    }
}
