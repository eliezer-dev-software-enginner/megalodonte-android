package megalodonte.components.inputs;
import megalodonte.base.state.State;
import megalodonte.props.InputProps;
/**
 * Multi-line {@link Input}. With the default {@code imeAction}, Enter inserts a
 * line break and raises no keyboard action (the hardware Enter key never does
 * here); without a height or min/max height the field starts 120dp tall.
 */
public final class TextAreaInput extends Input {
    /**
     * Creates a multi-line field bound to a state.
     *
     * @param state value shown and edited by the field
     * @param props size, appearance and keyboard options
     * @throws NullPointerException if {@code state} or {@code props} is {@code null}
     */
    public TextAreaInput(State<String> state, InputProps props) { super(state, props); }
    /**
     * Makes the renderer create a multi-line field.
     *
     * @return always {@code true}
     */
    @Override public boolean multiline() { return true; }
}
