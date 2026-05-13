import command.*;
import fsm.OrderStateMachine;
import model.Order;
import observer.AdminLogger;
import observer.CustomerNotifier;
import observer.StatisticsObserver;
import ui.OrderTrackingUI;

/**
 * Main class that serves as the entry point for the Order Tracking System.
 *
 * Run modes:
 *   java Main          → launches the Swing visual UI
 *   java Main --console → runs the original console-based test scenarios
 */
public class Main {

    public static void main(String[] args) {

        if (args.length > 0 && args[0].equalsIgnoreCase("--console")) {
            runConsoleDemo();
        } else {
            OrderTrackingUI.launch();
        }
    }

    // ================================================================
    // Console-based test scenarios (original demo, kept for reference)
    // ================================================================

    private static void runConsoleDemo() {

        // Create shared FSM and observers
        OrderStateMachine stateMachine = new OrderStateMachine();
        CustomerNotifier customerNotifier = new CustomerNotifier();
        AdminLogger adminLogger = new AdminLogger();
        StatisticsObserver statisticsObserver = new StatisticsObserver();

        System.out.println("==========================================================");
        System.out.println("     ORDER TRACKING SYSTEM - DESIGN PATTERN DEMO");
        System.out.println("==========================================================");

        // -------------------------------------------------------
        // Test Scenario 1: Successful full order flow
        // CREATED -> PAID -> PREPARING -> SHIPPED -> DELIVERED
        // -------------------------------------------------------
        System.out.println("\n----------------------------------------------------------");
        System.out.println("TEST SCENARIO 1: Successful Order Flow");
        System.out.println("Expected: CREATED -> PAID -> PREPARING -> SHIPPED -> DELIVERED");
        System.out.println("----------------------------------------------------------");

        Order order1 = new Order("1001");
        order1.addObserver(customerNotifier);
        order1.addObserver(adminLogger);
        order1.addObserver(statisticsObserver);

        OrderCommand payCmd = new PayOrderCommand(order1, stateMachine);
        OrderCommand prepareCmd = new PrepareOrderCommand(order1, stateMachine);
        OrderCommand shipCmd = new ShipOrderCommand(order1, stateMachine);
        OrderCommand deliverCmd = new DeliverOrderCommand(order1, stateMachine);

        payCmd.execute();
        prepareCmd.execute();
        shipCmd.execute();
        deliverCmd.execute();

        System.out.println("\nFinal state of Order " + order1.getOrderId() + ": " + order1.getCurrentState());

        // -------------------------------------------------------
        // Test Scenario 2: Invalid transition
        // Try to deliver an order directly from CREATED state
        // -------------------------------------------------------
        System.out.println("\n----------------------------------------------------------");
        System.out.println("TEST SCENARIO 2: Invalid Transition");
        System.out.println("Expected: CREATED -> DELIVERED should be REJECTED");
        System.out.println("----------------------------------------------------------");

        Order order2 = new Order("1002");
        order2.addObserver(customerNotifier);
        order2.addObserver(adminLogger);
        order2.addObserver(statisticsObserver);

        OrderCommand invalidDeliverCmd = new DeliverOrderCommand(order2, stateMachine);
        invalidDeliverCmd.execute();

        System.out.println("\nFinal state of Order " + order2.getOrderId() + ": " + order2.getCurrentState());

        // -------------------------------------------------------
        // Test Scenario 3: Cancellation from different states
        // Cancel from PAID state and PREPARING state
        // -------------------------------------------------------
        System.out.println("\n----------------------------------------------------------");
        System.out.println("TEST SCENARIO 3: Order Cancellation");
        System.out.println("Expected: Cancel from PAID and PREPARING states");
        System.out.println("----------------------------------------------------------");

        // Cancel from PAID
        System.out.println("\n--- Cancel from PAID state ---");
        Order order3a = new Order("1003");
        order3a.addObserver(customerNotifier);
        order3a.addObserver(adminLogger);
        order3a.addObserver(statisticsObserver);

        new PayOrderCommand(order3a, stateMachine).execute();
        new CancelOrderCommand(order3a, stateMachine).execute();

        System.out.println("\nFinal state of Order " + order3a.getOrderId() + ": " + order3a.getCurrentState());

        // Cancel from PREPARING
        System.out.println("\n--- Cancel from PREPARING state ---");
        Order order3b = new Order("1004");
        order3b.addObserver(customerNotifier);
        order3b.addObserver(adminLogger);
        order3b.addObserver(statisticsObserver);

        new PayOrderCommand(order3b, stateMachine).execute();
        new PrepareOrderCommand(order3b, stateMachine).execute();
        new CancelOrderCommand(order3b, stateMachine).execute();

        System.out.println("\nFinal state of Order " + order3b.getOrderId() + ": " + order3b.getCurrentState());

        // -------------------------------------------------------
        // Test Scenario 4: Invalid action after final state
        // Try to cancel a DELIVERED order and pay a CANCELLED order
        // -------------------------------------------------------
        System.out.println("\n----------------------------------------------------------");
        System.out.println("TEST SCENARIO 4: Invalid Action After Final State");
        System.out.println("Expected: Operations on DELIVERED and CANCELLED orders should be REJECTED");
        System.out.println("----------------------------------------------------------");

        // Try to cancel a delivered order (order1 is DELIVERED)
        System.out.println("\n--- Try to cancel DELIVERED order ---");
        new CancelOrderCommand(order1, stateMachine).execute();
        System.out.println("State of Order " + order1.getOrderId() + ": " + order1.getCurrentState());

        // Try to pay a cancelled order (order3a is CANCELLED)
        System.out.println("\n--- Try to pay CANCELLED order ---");
        new PayOrderCommand(order3a, stateMachine).execute();
        System.out.println("State of Order " + order3a.getOrderId() + ": " + order3a.getCurrentState());

        // Try to ship a cancelled order
        System.out.println("\n--- Try to ship CANCELLED order ---");
        new ShipOrderCommand(order3a, stateMachine).execute();
        System.out.println("State of Order " + order3a.getOrderId() + ": " + order3a.getCurrentState());

        // -------------------------------------------------------
        // Statistics Summary
        // -------------------------------------------------------
        statisticsObserver.printSummary();

        System.out.println("\n==========================================================");
        System.out.println("     ALL TEST SCENARIOS COMPLETED SUCCESSFULLY");
        System.out.println("==========================================================");
    }
}
