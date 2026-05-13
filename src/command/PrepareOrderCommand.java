package command;

import fsm.InvalidTransitionException;
import fsm.OrderStateMachine;
import model.Order;
import model.OrderEvent;
import model.OrderState;

/**
 * Concrete command that executes the PREPARE_ORDER event.
 * Transitions an order from PAID to PREPARING.
 */
public class PrepareOrderCommand implements OrderCommand {

    private final Order order;
    private final OrderStateMachine stateMachine;

    public PrepareOrderCommand(Order order, OrderStateMachine stateMachine) {
        this.order = order;
        this.stateMachine = stateMachine;
    }

    @Override
    public void execute() {
        System.out.println("\nExecuting PrepareOrderCommand...");
        try {
            OrderState nextState = stateMachine.getNextState(order.getCurrentState(), OrderEvent.PREPARE_ORDER);
            order.setState(nextState);
        } catch (InvalidTransitionException e) {
            System.out.println(e.getMessage());
            System.out.println("Current state remains " + order.getCurrentState() + ".");
        }
    }
}
