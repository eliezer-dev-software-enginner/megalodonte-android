package megalodonte.components.inputs;
/**
 * Result of an {@link Input} change or format handler: the text to show in the
 * field and the value to store in the state, which may differ (e.g. display
 * {@code "1.234,50"} while storing {@code "1234.50"}). A {@code null} component
 * means "keep": a {@code null} display value keeps the text as typed, a
 * {@code null} state value leaves the state unchanged.
 *
 * @param displayValue text written into the native field, or {@code null} to keep the typed text
 * @param stateValue value stored in the input's state, or {@code null} to leave it unchanged
 */
public record OnChangeResult(String displayValue, String stateValue) {
    /**
     * Bean-style alias of {@link #displayValue()}.
     *
     * @return the text to display, or {@code null} to keep the typed text
     */
    public String getDisplayValue() { return displayValue; }
    /**
     * Bean-style alias of {@link #stateValue()}.
     *
     * @return the value to store, or {@code null} to leave the state unchanged
     */
    public String getStateValue() { return stateValue; }
    /**
     * Creates a result whose display and stored values differ.
     *
     * @param display text to show, or {@code null} to keep the typed text
     * @param state value to store, or {@code null} to leave the state unchanged
     * @return a new result
     */
    public static OnChangeResult of(String display, String state) { return new OnChangeResult(display, state); }
    /**
     * Creates a result that shows and stores the same text; this is what an
     * {@link Input} without an {@code onChange} handler uses.
     *
     * @param value text to show and store
     * @return a new result with both parts equal to {@code value}
     */
    public static OnChangeResult same(String value) { return new OnChangeResult(value, value); }
}
