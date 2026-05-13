package command;

/**
 * Command interface for the Command Pattern.
 * Each concrete command encapsulates a specific order action.
 */
public interface OrderCommand {

    /**
     * Executes the command, triggering the corresponding
     * FSM transition and updating the order state.
     */
    void execute();
}
