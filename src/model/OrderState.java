package model;

/**
 * Enum representing the possible states of an order in the system.
 * These states form the nodes of the Finite State Machine.
 */
public enum OrderState {
    CREATED,
    PAID,
    PREPARING,
    SHIPPED,
    DELIVERED,
    CANCELLED
}
