package command;

import fsm.InvalidTransitionException;
import fsm.OrderStateMachine;
import model.Order;
import model.OrderEvent;
import model.OrderState;

/**
 * Concrete command that executes the PAY_ORDER event.
 * Transitions an order from CREATED to PAID.
 */
public class PayOrderCommand implements OrderCommand {

    private final Order order;
    private final OrderStateMachine stateMachine;

    public PayOrderCommand(Order order, OrderStateMachine stateMachine) {
        this.order = order;
        this.stateMachine = stateMachine;
    }

    @Override
    public void execute() {
        System.out.println("\nExecuting PayOrderCommand...");
        try {
            OrderState nextState = stateMachine.getNextState(order.getCurrentState(), OrderEvent.PAY_ORDER);
            order.setState(nextState);
        } catch (InvalidTransitionException e) {
            System.out.println(e.getMessage());
            System.out.println("Current state remains " + order.getCurrentState() + ".");
        }
    }
}
