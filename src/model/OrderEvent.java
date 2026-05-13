package model;

/**
 * Enum representing the possible events (actions) that can trigger
 * state transitions in the order tracking system.
 * These events form the edges of the Finite State Machine.
 */
public enum OrderEvent {
    PAY_ORDER,
    PREPARE_ORDER,
    SHIP_ORDER,
    DELIVER_ORDER,
    CANCEL_ORDER
}
