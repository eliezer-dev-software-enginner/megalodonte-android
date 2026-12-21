package megalodonte.components.inputs;

/**
 * Handles an IME action and optionally invokes its native default behavior.
 * Registered with {@link Input#onKeyboardAction(KeyboardActionHandler)}; it
 * receives the action button chosen by {@code InputProps.imeAction} and, on a
 * single-line field, the hardware Enter key.
 */
@FunctionalInterface
public interface KeyboardActionHandler {
    /**
     * Reacts to the keyboard action. Not calling {@code performDefaultAction}
     * suppresses the native behavior, e.g. to validate before moving on.
     *
     * @param performDefaultAction runs the native default: hide the keyboard for
     *                             DONE, move focus for NEXT/PREVIOUS, nothing for the others
     */
    void onKeyboardAction(Runnable performDefaultAction);
}
