package ui;

import command.*;
import fsm.OrderStateMachine;
import model.Order;
import model.OrderState;
import observer.AdminLogger;
import observer.CustomerNotifier;
import observer.StatisticsObserver;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Simple Swing-based visual layer for the Order Tracking System.
 * This class is a thin UI wrapper — all business logic remains in the
 * existing Command, Observer, FSM, and Order classes.
 */
public class OrderTrackingUI extends JFrame {

    private static int orderCounter = 1001;

    // Core business objects (unchanged)
    private Order order;
    private final OrderStateMachine stateMachine;
    private final CustomerNotifier customerNotifier;
    private final AdminLogger adminLogger;
    private final StatisticsObserver statisticsObserver;

    // UI components
    private JLabel orderIdValue;
    private JLabel stateValue;
    private JTextArea logArea;
    private JButton payBtn, prepareBtn, shipBtn, deliverBtn, cancelBtn;

    public OrderTrackingUI() {
        stateMachine = new OrderStateMachine();
        customerNotifier = new CustomerNotifier();
        adminLogger = new AdminLogger();
        statisticsObserver = new StatisticsObserver();

        setupWindow();
        buildUI();
        createNewOrder();
        setVisible(true);
    }

    private void setupWindow() {
        setTitle("Order Tracking System — FSM + Command + Observer Demo");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 560);
        setMinimumSize(new Dimension(580, 420));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(12, 12, 12, 12));
    }

    // ----------------------------------------------------------------
    // UI construction
    // ----------------------------------------------------------------

    private void buildUI() {
        add(buildInfoPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildLogPanel(), BorderLayout.SOUTH);
    }

    /** Top section — Order ID and current state labels. */
    private JPanel buildInfoPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 15, 0));
        panel.setBorder(createSection("Order Information"));

        JPanel idPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        idPanel.add(label("Order ID:  ", Font.BOLD, 15));
        orderIdValue = label("---", Font.BOLD, 15);
        idPanel.add(orderIdValue);

        JPanel stPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        stPanel.add(label("Current State:  ", Font.BOLD, 15));
        stateValue = label("---", Font.BOLD, 16);
        stPanel.add(stateValue);

        panel.add(idPanel);
        panel.add(stPanel);
        return panel;
    }

    /** Middle section — action buttons + utility buttons. */
    private JPanel buildCenterPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 6));

        // Five action buttons
        JPanel actions = new JPanel(new GridLayout(1, 5, 8, 0));
        actions.setBorder(createSection("Order Actions"));

        payBtn     = actionButton("Pay Order",     new Color(46, 125, 50));
        prepareBtn = actionButton("Prepare Order", new Color(245, 124, 0));
        shipBtn    = actionButton("Ship Order",    new Color(21, 101, 192));
        deliverBtn = actionButton("Deliver Order", new Color(0, 131, 143));
        cancelBtn  = actionButton("Cancel Order",  new Color(198, 40, 40));

        payBtn.addActionListener(e ->
                runCommand(() -> new PayOrderCommand(order, stateMachine).execute()));
        prepareBtn.addActionListener(e ->
                runCommand(() -> new PrepareOrderCommand(order, stateMachine).execute()));
        shipBtn.addActionListener(e ->
                runCommand(() -> new ShipOrderCommand(order, stateMachine).execute()));
        deliverBtn.addActionListener(e ->
                runCommand(() -> new DeliverOrderCommand(order, stateMachine).execute()));
        cancelBtn.addActionListener(e ->
                runCommand(() -> new CancelOrderCommand(order, stateMachine).execute()));

        actions.add(payBtn);
        actions.add(prepareBtn);
        actions.add(shipBtn);
        actions.add(deliverBtn);
        actions.add(cancelBtn);

        // Utility row
        JPanel util = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton newBtn = new JButton("New Order");
        newBtn.addActionListener(e -> createNewOrder());
        JButton clearBtn = new JButton("Clear Log");
        clearBtn.addActionListener(e -> logArea.setText(""));
        util.add(newBtn);
        util.add(clearBtn);

        wrapper.add(actions, BorderLayout.CENTER);
        wrapper.add(util, BorderLayout.SOUTH);
        return wrapper;
    }

    /** Bottom section — scrollable log / notification area. */
    private JPanel buildLogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(createSection("System Log / Notifications"));

        logArea = new JTextArea(14, 60);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logArea.setBackground(new Color(245, 245, 245));
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);

        JScrollPane sp = new JScrollPane(logArea);
        sp.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    // ----------------------------------------------------------------
    // Core interaction logic
    // ----------------------------------------------------------------

    /** Creates a fresh order and registers observers. */
    private void createNewOrder() {
        String id = String.valueOf(orderCounter++);
        String output = captureOutput(() -> {
            order = new Order(id);
            order.addObserver(customerNotifier);
            order.addObserver(adminLogger);
            order.addObserver(statisticsObserver);
        });
        logArea.append("=== New Order Created ===\n");
        logArea.append(output + "\n");
        refreshUI();
    }

    /**
     * Executes a command action, captures all System.out messages
     * produced by Command and Observer classes, and displays them
     * in the log area.
     */
    private void runCommand(Runnable action) {
        String output = captureOutput(action);
        logArea.append(output + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
        refreshUI();
    }

    /**
     * Temporarily redirects System.out to capture printed output
     * from the existing business-logic classes without modifying them.
     */
    private String captureOutput(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));
        try {
            action.run();
        } finally {
            System.out.flush();
            System.setOut(original);
        }
        String captured = buffer.toString();
        original.print(captured);   // echo to real console as well
        return captured;
    }

    // ----------------------------------------------------------------
    // UI refresh helpers
    // ----------------------------------------------------------------

    private void refreshUI() {
        if (order == null) return;
        OrderState state = order.getCurrentState();

        orderIdValue.setText(order.getOrderId());
        stateValue.setText(state.name());
        stateValue.setForeground(colorFor(state));

        // Enable only the buttons whose transitions are valid from the current state
        payBtn.setEnabled(state == OrderState.CREATED);
        prepareBtn.setEnabled(state == OrderState.PAID);
        shipBtn.setEnabled(state == OrderState.PREPARING);
        deliverBtn.setEnabled(state == OrderState.SHIPPED);
        cancelBtn.setEnabled(
                state == OrderState.CREATED ||
                state == OrderState.PAID ||
                state == OrderState.PREPARING);
    }

    private Color colorFor(OrderState state) {
        switch (state) {
            case CREATED:   return new Color(33, 150, 243);
            case PAID:      return new Color(245, 124, 0);
            case PREPARING: return new Color(171, 71, 188);
            case SHIPPED:   return new Color(0, 131, 143);
            case DELIVERED:  return new Color(46, 125, 50);
            case CANCELLED:  return new Color(198, 40, 40);
            default:         return Color.BLACK;
        }
    }

    // ----------------------------------------------------------------
    // Small factory helpers for consistent styling
    // ----------------------------------------------------------------

    private JLabel label(String text, int style, int size) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", style, size));
        return l;
    }

    private JButton actionButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.darker(), 1),
                BorderFactory.createEmptyBorder(8, 4, 8, 4)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private TitledBorder createSection(String title) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), title,
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 13));
    }

    /** Entry point — launches the UI on the Event Dispatch Thread. */
    public static void launch() {
        SwingUtilities.invokeLater(OrderTrackingUI::new);
    }
}
