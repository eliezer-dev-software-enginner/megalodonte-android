package megalodonte.components;

import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.base.state.ReadableState;
import megalodonte.props.TextProps;

/**
 * Read-only text, static or bound to a string state.
 * <p>
 * Rendered as a {@code TextView} marked as a polite accessibility live region,
 * so screen readers announce changes. A state-bound text updates the mounted
 * view without a new render; the state must be changed on the UI thread and
 * must not hold {@code null}. Font sizes in the props are in sp, multiplied
 * by the global {@code ScaleProvider} factor; without a size the theme body
 * size is used.
 * </p>
 */
public final class Text extends Component {
    private final String value;
    private final ReadableState<String> state;
    private final TextProps props;
    /**
     * Creates static text with the theme's default style.
     *
     * @param value text to show
     */
    public Text(String value) { this(value, new TextProps()); }
    /**
     * Creates static text with custom style.
     *
     * @param value text to show
     * @param props size, color, tone, weight, family and alignment
     */
    public Text(String value, TextProps props) {
        this.value = Objects.requireNonNull(value);
        this.state = null;
        this.props = Objects.requireNonNull(props);
    }
    /**
     * Creates text that follows a state, with the theme's default style.
     *
     * @param state text to show; must not hold {@code null}
     */
    public Text(ReadableState<String> state) { this(state, new TextProps()); }
    /**
     * Creates text that follows a state, with custom style.
     *
     * @param state text to show; must not hold {@code null}
     * @param props size, color, tone, weight, family and alignment
     */
    public Text(ReadableState<String> state, TextProps props) {
        this.value = null;
        this.state = Objects.requireNonNull(state);
        this.props = Objects.requireNonNull(props);
    }
    /**
     * Returns the text to show now.
     *
     * @return the static value, or the state's current value
     * @throws NullPointerException when the bound state holds {@code null}
     */
    public String value() { return state == null ? value : Objects.requireNonNull(state.get()); }
    /**
     * Returns the bound state.
     *
     * @return the state, or {@code null} for static text
     */
    public ReadableState<String> state() { return state; }
    /**
     * Returns the style options.
     *
     * @return the props given to the constructor
     */
    public TextProps props() { return props; }
}
