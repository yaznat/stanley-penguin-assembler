package debug;

/**
 * An {@code Action} contains the necessary information about the next line in a
 * Stanley/Penguin program so that the debugger can visually mimic its
 * execution.
 * 
 * <p>
 * Actions don't necessarily represent intuitive Stanley/Penguin concepts, but
 * rather are
 * abstract summaries of changes from line to line.
 * 
 * @param type  The kind of action.
 * @param value The value specific to the action (address, etc.).
 */
public record Action(ActionType type, int value) {
}
