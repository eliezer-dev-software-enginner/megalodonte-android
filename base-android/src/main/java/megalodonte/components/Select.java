package megalodonte.components;

import java.util.List;
import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;
import megalodonte.props.SelectProps;

/** Native Android selection control with a two-way String state. */
public final class Select extends Component {
    public final State<String> state;
    public final List<String> options;
    public final SelectProps props;

    public Select(State<String> state, List<String> options) {
        this(state, options, new SelectProps());
    }

    public Select(State<String> state, List<String> options, SelectProps props) {
        this.state = Objects.requireNonNull(state);
        this.options = List.copyOf(Objects.requireNonNull(options));
        this.props = Objects.requireNonNull(props);
    }
}
