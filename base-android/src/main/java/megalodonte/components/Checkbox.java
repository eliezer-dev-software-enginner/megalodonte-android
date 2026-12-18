package megalodonte.components;
import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;
import megalodonte.props.CheckboxProps;
/**
 * Native check box with a text label, bound in both directions to a boolean
 * state: user taps set the state, and state changes update the box without
 * echoing a new change event. A {@code null} state value shows unchecked.
 */
public final class Checkbox extends Component {
    /** Text shown next to the box. */
    public final String label;
    /** Checked value, bound in both directions. */
    public final State<Boolean> state;
    /** Label text styling. */
    public final CheckboxProps props;
    /**
     * Creates a check box with default text styling.
     *
     * @param label text shown next to the box, also read by screen readers
     * @param state checked value; written on the UI thread when the user taps
     */
    public Checkbox(String label, State<Boolean> state) { this(label, state, new CheckboxProps()); }
    /**
     * Creates a check box with custom label styling.
     *
     * @param label text shown next to the box, also read by screen readers
     * @param state checked value; written on the UI thread when the user taps
     * @param props label text styling (size, color, weight; may be reactive)
     */
    public Checkbox(String label, State<Boolean> state, CheckboxProps props) {
        this.label = Objects.requireNonNull(label); this.state = Objects.requireNonNull(state); this.props = Objects.requireNonNull(props);
    }
}
