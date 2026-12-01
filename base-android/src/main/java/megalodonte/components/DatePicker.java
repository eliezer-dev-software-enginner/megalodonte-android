package megalodonte.components;

import java.time.LocalDate;
import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;
import megalodonte.props.DatePickerProps;

/** Native Android date picker; state contains an ISO-8601 yyyy-MM-dd date. */
public final class DatePicker extends Component {
    public final State<String> state;
    public final DatePickerProps props;
    public DatePicker(State<String> state) { this(state, new DatePickerProps()); }
    public DatePicker(State<String> state, DatePickerProps props) {
        this.state = Objects.requireNonNull(state);
        this.props = Objects.requireNonNull(props);
    }
    public static DatePicker localDate(State<LocalDate> state) {
        return localDate(state, new DatePickerProps());
    }
    public static DatePicker localDate(State<LocalDate> state, DatePickerProps props) {
        Objects.requireNonNull(state);
        Objects.requireNonNull(props).value(state);
        LocalDate value = state.get();
        return new DatePicker(State.of(value == null ? "" : value.toString()), props);
    }
}
