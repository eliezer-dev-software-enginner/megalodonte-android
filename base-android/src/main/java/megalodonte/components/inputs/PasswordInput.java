package megalodonte.components.inputs;
import megalodonte.base.state.State;
import megalodonte.props.InputProps;
/**
 * {@link Input} whose characters are masked (Android password input type).
 * An eye button at the end of the field shows the text and masks it again.
 * Behaves like a single-line {@code Input} in every other respect.
 */
public final class PasswordInput extends Input {
    /**
     * Creates a password field bound to a state.
     *
     * @param state value shown (masked) and edited by the field
     * @param props size, appearance and keyboard options
     * @throws NullPointerException if {@code state} or {@code props} is {@code null}
     */
    public PasswordInput(State<String> state, InputProps props) { super(state, props); }
    /**
     * Makes the renderer mask the typed characters.
     *
     * @return always {@code true}
     */
    @Override public boolean password() { return true; }
}
