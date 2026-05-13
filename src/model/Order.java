package model;

import observer.OrderObserver;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents an order in the e-commerce system.
 * Acts as the Subject in the Observer Pattern — it maintains a list
 * of observers and notifies them whenever the order state changes.
 */
public class Order {

    private final String orderId;
    private OrderState currentState;
    private final List<OrderObserver> observers;

    public Order(String orderId) {
        this.orderId = orderId;
        this.currentState = OrderState.CREATED;
        this.observers = new ArrayList<>();
        System.out.println("Order " + orderId + " created with state " + currentState + ".");
    }

    public String getOrderId() {
        return orderId;
    }

    public OrderState getCurrentState() {
        return currentState;
    }

    /**
     * Updates the order state and notifies all registered observers.
     *
     * @param newState the new state to transition to
     */
    public void setState(OrderState newState) {
        OrderState oldState = this.currentState;
        this.currentState = newState;
        System.out.println("Order state changed from " + oldState + " to " + newState + ".");
        notifyObservers(oldState, newState);
    }

    // ---- Observer management methods ----

    public void addObserver(OrderObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(OrderObserver observer) {
        observers.remove(observer);
    }

    /**
     * Notifies all registered observers about the state change.
     */
    private void notifyObservers(OrderState oldState, OrderState newState) {
        for (OrderObserver observer : observers) {
            observer.update(this, oldState, newState);
        }
    }
}
