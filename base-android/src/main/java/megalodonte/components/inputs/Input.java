package megalodonte.components.inputs;
import java.util.Objects;
import java.util.function.Function;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;
import megalodonte.base.state.ReadableState;
import megalodonte.components.ResourceIcon;
import megalodonte.props.InputProps;

/**
 * Single-line text field bound to a {@code State<String>}, rendered as a native
 * {@code EditText} (wrapped in a Material {@code TextInputLayout} unless the
 * variant is {@code PLAIN}).
 * <p>
 * Data flow: the runtime observes {@link #displayState()} and writes its value
 * into the native field, so changing {@link #state} from code updates the text.
 * Each edit made by the user arrives as a {@code change} event and goes through
 * {@link #dispatchChange(String)}, which may store a different value than the
 * one shown (for masks and formatting, via {@link OnChangeResult}). Writes done
 * by the runtime itself do not raise new {@code change} events.
 * <p>
 * Subclasses switch the native mode: {@link PasswordInput} hides the text and
 * {@link TextAreaInput} allows several lines.
 */
public class Input extends Component {
    /** Value of the field; observed by the runtime and updated by user edits. */
    public final State<String> state;
    /** Size, appearance and keyboard options read when the native view is created. */
    public final InputProps props;
    private Function<String, OnChangeResult> onChange;
    private Function<String, OnChangeResult> onInitialize;
    private Runnable onEnter;
    private KeyboardActionHandler onKeyboardAction;
    private ResourceIcon icon;
    /**
     * Creates a field with default {@link InputProps} (fills the parent's width).
     *
     * @param state value shown and edited by the field
     * @throws NullPointerException if {@code state} is {@code null}
     */
    public Input(State<String> state) { this(state, new InputProps()); }
    /**
     * Creates a field bound to an existing state.
     *
     * @param state value shown and edited by the field
     * @param props size, appearance and keyboard options
     * @throws NullPointerException if {@code state} or {@code props} is {@code null}
     */
    public Input(State<String> state, InputProps props) { this.state = Objects.requireNonNull(state); this.props = Objects.requireNonNull(props); }
    /**
     * Creates a field that owns a new state started with {@code value}; read it
     * back through {@link #state}.
     *
     * @param value initial text; {@code null} is shown as an empty field
     */
    public Input(String value) { this(State.of(value)); }
    /**
     * Intercepts each user edit before it reaches the state. The handler gets
     * the text as typed and returns what to show and what to store; returning
     * {@code null}, or a result with {@code null} parts, keeps the typed text
     * and/or leaves the state unchanged (see {@link #dispatchChange(String)}).
     * Without a handler the state receives the typed text as is.
     *
     * @param handler maps the typed text to a display value and a state value
     * @return this input, for chaining
     * @throws NullPointerException if {@code handler} is {@code null}
     */
    public Input onChange(Function<String, OnChangeResult> handler) { onChange = Objects.requireNonNull(handler); return this; }
    /**
     * Formats the state value for display. Despite the name, the handler is not
     * limited to the first render: it runs every time the state value is shown,
     * i.e. on {@link #value()} and on every change of {@link #displayState()}.
     * Only {@link OnChangeResult#displayValue()} is used; the state value part is ignored.
     *
     * @param handler maps the stored text (never {@code null}) to the displayed text
     * @return this input, for chaining
     * @throws NullPointerException if {@code handler} is {@code null}
     */
    public Input onInitialize(Function<String, OnChangeResult> handler) { onInitialize = Objects.requireNonNull(handler); return this; }
    /**
     * Runs an action when the user confirms the field (keyboard action button
     * or hardware Enter on a single-line field). It replaces the native default
     * action, so the keyboard is not hidden and focus does not move; it is
     * ignored when {@link #onKeyboardAction(KeyboardActionHandler)} is set.
     *
     * @param handler action to run on confirmation
     * @return this input, for chaining
     * @throws NullPointerException if {@code handler} is {@code null}
     */
    public Input onEnter(Runnable handler) { onEnter = Objects.requireNonNull(handler); return this; }
    /**
     * Handles the keyboard action button (the one chosen by
     * {@code InputProps.imeAction}) with access to its native default
     * (hide the keyboard for DONE, move focus for NEXT/PREVIOUS). Takes
     * precedence over {@link #onEnter(Runnable)}.
     *
     * @param handler receives the action and a runnable that performs the native default
     * @return this input, for chaining
     * @throws NullPointerException if {@code handler} is {@code null}
     */
    public Input onKeyboardAction(KeyboardActionHandler handler) { onKeyboardAction = Objects.requireNonNull(handler); return this; }
    /**
     * Shows a native icon at the start of the field, before the text and the
     * placeholder. Without a tint the icon follows the theme's secondary text color.
     *
     * @param value icon drawn 12dp before the text, at the icon's own size in dp
     * @return this input, for chaining
     * @throws NullPointerException if {@code value} is {@code null}
     */
    public Input icon(ResourceIcon value) { icon = Objects.requireNonNull(value); return this; }
    /**
     * Returns the leading icon read by the renderer.
     *
     * @return the icon, or {@code null} when none was set
     */
    public ResourceIcon icon() { return icon; }
    /**
     * Returns the text the field should show for the current state.
     *
     * @return the state value formatted by {@link #onInitialize}, never {@code null}
     */
    public String value() { return formatted(state.get()); }
    /**
     * Returns a view of {@link #state} that applies the display formatting.
     * The runtime observes it and pushes each new value into the native field.
     *
     * @return a derived state with the text to display
     */
    public ReadableState<String> displayState() { return state.map(this::formatted); }
    /**
     * Applies the {@link #onInitialize} formatter, treating {@code null} as an
     * empty string. When there is no formatter, or it returns {@code null} or a
     * {@code null} display value, the raw text is shown.
     *
     * @param value stored text, possibly {@code null}
     * @return the text to display, never {@code null}
     */
    private String formatted(String value) {
        String safe = value == null ? "" : value;
        if (onInitialize == null) return safe;
        OnChangeResult result = onInitialize.apply(safe);
        return result == null || result.displayValue() == null ? safe : result.displayValue();
    }
    /**
     * Processes a user edit, called by the runtime for each {@code change}
     * event. Runs {@link #onChange} (or keeps the text as is), stores the
     * resulting state value when it is not {@code null}, and returns the text
     * the runtime writes back into the field. When that text differs from what
     * was typed, the native field is replaced and the cursor moves to the end.
     * <p>
     * Side effect: setting the state also notifies {@link #displayState()}
     * observers, so the field may receive the formatted state value just
     * before the returned display value.
     *
     * @param value text currently in the native field
     * @return the text to show: the handler's display value, or {@code value}
     *         when the handler returns {@code null} or a {@code null} display value
     */
    public String dispatchChange(String value) {
        OnChangeResult result = onChange == null ? OnChangeResult.same(value) : onChange.apply(value);
        if (result == null) return value;
        if (result.stateValue() != null) state.set(result.stateValue());
        return result.displayValue() == null ? value : result.displayValue();
    }
    /**
     * Runs the {@link #onEnter} handler, if any, for an {@code enter} event.
     * The Android bridge reports confirmations as {@code keyboardAction}
     * instead, handled by {@link #dispatchKeyboardAction(Runnable)}.
     */
    public void dispatchEnter() { if (onEnter != null) onEnter.run(); }
    /**
     * Resolves a keyboard action event. Priority: the
     * {@link #onKeyboardAction} handler (which decides whether to call the
     * native default), then {@link #onEnter} (native default skipped), and
     * finally the native default alone.
     *
     * @param performDefaultAction native behavior of the action (hide keyboard,
     *                             move focus or nothing)
     * @throws NullPointerException if {@code performDefaultAction} is {@code null}
     */
    public void dispatchKeyboardAction(Runnable performDefaultAction) {
        Runnable nativeDefault = Objects.requireNonNull(performDefaultAction);
        if (onKeyboardAction != null) onKeyboardAction.onKeyboardAction(nativeDefault);
        else if (onEnter != null) onEnter.run();
        else nativeDefault.run();
    }
    /**
     * Tells the renderer whether to hide the typed characters (password input type).
     *
     * @return {@code false} here; {@link PasswordInput} returns {@code true}
     */
    public boolean password() { return false; }
    /**
     * Tells the renderer whether the field accepts several lines. A multiline
     * field has no default Enter action (Enter inserts a line break) and, without
     * a height or min/max height, starts 120dp tall.
     *
     * @return {@code false} here; {@link TextAreaInput} returns {@code true}
     */
    public boolean multiline() { return false; }
}
