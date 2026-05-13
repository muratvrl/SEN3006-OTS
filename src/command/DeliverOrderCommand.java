package command;

import fsm.InvalidTransitionException;
import fsm.OrderStateMachine;
import model.Order;
import model.OrderEvent;
import model.OrderState;

/**
 * Concrete command that executes the DELIVER_ORDER event.
 * Transitions an order from SHIPPED to DELIVERED.
 */
public class DeliverOrderCommand implements OrderCommand {

    private final Order order;
    private final OrderStateMachine stateMachine;

    public DeliverOrderCommand(Order order, OrderStateMachine stateMachine) {
        this.order = order;
        this.stateMachine = stateMachine;
    }

    @Override
    public void execute() {
        System.out.println("\nExecuting DeliverOrderCommand...");
        try {
            OrderState nextState = stateMachine.getNextState(order.getCurrentState(), OrderEvent.DELIVER_ORDER);
            order.setState(nextState);
        } catch (InvalidTransitionException e) {
            System.out.println(e.getMessage());
            System.out.println("Current state remains " + order.getCurrentState() + ".");
        }
    }
}
