package megalodonte.components;

import java.util.List;
import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;
import megalodonte.props.SelectProps;

/**
 * Native Android selection control with a two-way String state.
 * <p>
 * Rendered as a {@code Spinner}, or as a text field with a dropdown when the
 * props make it searchable. Choosing an option writes it to the state; a
 * state change selects the matching option. A value that is not among the
 * options is ignored by the Spinner, which keeps showing (and, on its
 * initial layout, writes back) its current option, the first one by default.
 * </p>
 */
public final class Select extends Component {
    /** Selected option, bound in both directions. */
    public final State<String> state;
    /** Immutable choices, in display order. */
    public final List<String> options;
    /** Styling, size limits and searchable mode. */
    public final SelectProps props;

    /**
     * Creates a Spinner-style select with default props.
     *
     * @param state   selected option; written on the UI thread when the user chooses
     * @param options choices in display order; copied
     */
    public Select(State<String> state, List<String> options) {
        this(state, options, new SelectProps());
    }

    /**
     * Creates a select with custom props.
     *
     * @param state   selected option; written on the UI thread when the user chooses
     * @param options choices in display order; copied, so later changes to
     *                the list are not shown
     * @param props   text styling, size limits and the searchable mode
     */
    public Select(State<String> state, List<String> options, SelectProps props) {
        this.state = Objects.requireNonNull(state);
        this.options = List.copyOf(Objects.requireNonNull(options));
        this.props = Objects.requireNonNull(props);
    }
}
