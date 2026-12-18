package megalodonte.components;

import java.time.LocalDate;
import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;
import megalodonte.props.DatePickerProps;

/**
 * Native Android date picker; state contains an ISO-8601 yyyy-MM-dd date.
 * <p>
 * Rendered as a single-line text field. The state always stores ISO text
 * (e.g. {@code "2026-12-18"}); the field shows it with the props formatter
 * (ISO when none is set). A read-only field opens the system date dialog on
 * tap; an editable one opens it on long press and parses typed text with the
 * formatter when focus leaves, reverting text it cannot parse. An empty
 * string means "no date".
 * </p>
 */
public final class DatePicker extends Component {
    /** Selected date as ISO-8601 text ({@code yyyy-MM-dd}), or empty for none. */
    public final State<String> state;
    /** Placeholder, display format, editability and optional {@code LocalDate} binding. */
    public final DatePickerProps props;
    /**
     * Creates a read-only picker with default props.
     *
     * @param state ISO-8601 date text, or empty for none; written on the UI
     *              thread when the user picks a date
     */
    public DatePicker(State<String> state) { this(state, new DatePickerProps()); }
    /**
     * Creates a picker with custom props.
     *
     * @param state ISO-8601 date text, or empty for none
     * @param props placeholder, display pattern, editability and an optional
     *              {@code LocalDate} state kept in sync with {@code state}
     */
    public DatePicker(State<String> state, DatePickerProps props) {
        this.state = Objects.requireNonNull(state);
        this.props = Objects.requireNonNull(props);
    }
    /**
     * Creates a picker bound to a {@code LocalDate} state with default props.
     *
     * @param state selected date, or {@code null} for none
     * @return the picker
     * @see #localDate(State, DatePickerProps)
     */
    public static DatePicker localDate(State<LocalDate> state) {
        return localDate(state, new DatePickerProps());
    }
    /**
     * Creates a picker bound to a {@code LocalDate} state.
     * <p>Side effect: {@code props.value(state)} is set, so {@code props}
     * should not be shared with another picker. Internally a new ISO text
     * state is created from the current date; while mounted, the bridge keeps
     * both states in sync in both directions.</p>
     *
     * @param state selected date, or {@code null} for none
     * @param props picker options; modified as described above
     * @return the picker
     */
    public static DatePicker localDate(State<LocalDate> state, DatePickerProps props) {
        Objects.requireNonNull(state);
        Objects.requireNonNull(props).value(state);
        LocalDate value = state.get();
        return new DatePicker(State.of(value == null ? "" : value.toString()), props);
    }
}
