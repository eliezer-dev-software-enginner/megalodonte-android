package megalodonte.components;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

import megalodonte.base.components.Component;
import megalodonte.props.ButtonProps;

/**
 * Native push button with a text label and an optional icon.
 * <p>
 * Rendered as an {@code android.widget.Button}. Taps reach the runtime as a
 * {@code "click"} event and run the {@link #onClick(Runnable)} callback on the
 * UI thread. Reactive props (background, font size, text color, weight)
 * restyle the mounted button without a new render.
 * </p>
 */
public final class Button extends Component {
    private final String label;
    private final ButtonProps props;
    private Runnable onClick = () -> {};
    private BooleanSupplier onLongPress;
    private ResourceIcon icon;
    private String accessibleLabel;
    /**
     * Creates a button with default props (wraps its label, theme colors).
     *
     * @param label visible text
     */
    public Button(String label) { this(label, new ButtonProps()); }
    /**
     * Creates a button with custom styling and sizing.
     *
     * @param label visible text; also what screen readers announce unless
     *              {@link #accessibleLabel(String)} is set
     * @param props appearance and size; a negative height means "wrap
     *              content", otherwise the height is in dp
     */
    public Button(String label, ButtonProps props) {
        this.label = Objects.requireNonNull(label);
        this.props = Objects.requireNonNull(props);
    }
    /**
     * Sets the tap callback, replacing the previous one. The default does nothing.
     *
     * @param action runs on the UI thread after each tap
     * @return this button, for chaining
     */
    public Button onClick(Runnable action) { onClick = Objects.requireNonNull(action); return this; }
    /**
     * Sets a tap callback that receives this button, e.g. to read its label.
     *
     * @param action runs on the UI thread after each tap
     * @return this button, for chaining
     */
    public Button onClick(Consumer<Button> action) {
        Objects.requireNonNull(action);
        return onClick(() -> action.accept(this));
    }
    /**
     * Sets what happens when the finger is held on the button, replacing the
     * previous action. When the action returns {@code true}, the device gives the
     * {@code LONG_PRESS} vibration of {@code Haptics}, stronger than a tap,
     * whether or not {@code Haptics.onTaps} is on, and the release does not run {@link #onClick(Runnable)}. When it returns {@code false}, nothing
     * vibrates and the release counts as a normal tap.
     *
     * <p>People do not discover a long press on their own, so offer the same
     * action somewhere visible when it matters.</p>
     *
     * @param action runs on the UI thread; returns whether it did something
     * @return this button, for chaining
     */
    public Button onLongPress(BooleanSupplier action) { onLongPress = Objects.requireNonNull(action); return this; }
    /**
     * Returns whether a long-press action was set.
     *
     * @return {@code true} after {@link #onLongPress(BooleanSupplier)}
     */
    public boolean hasLongPress() { return onLongPress != null; }
    /**
     * Draws a drawable next to the label (start side by default, end side
     * when the props ask for the icon on the right), spaced 8 dp from it. The
     * icon is tinted with the label color unless it has its own tint. It is
     * not mounted as a separate child component.
     *
     * @param value icon resource, size in dp and optional tint
     * @return this button, for chaining
     */
    public Button icon(ResourceIcon value) { icon = Objects.requireNonNull(value); return this; }
    /**
     * Returns the icon drawn next to the label.
     *
     * @return the icon, or {@code null} when none was set
     */
    public ResourceIcon icon() { return icon; }
    /**
     * Sets the text announced by screen readers instead of the visible label
     * (Android {@code contentDescription}); useful for short or icon-like
     * labels such as {@code "+"}.
     *
     * @param value spoken description
     * @return this button, for chaining
     * @throws IllegalArgumentException when {@code value} is null or blank
     */
    public Button accessibleLabel(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Button accessible label must not be blank");
        }
        accessibleLabel = value;
        return this;
    }
    /**
     * Returns the spoken description.
     *
     * @return the accessible label, or {@code null} to announce the visible label
     */
    public String accessibleLabel() { return accessibleLabel; }
    /**
     * Returns the visible text.
     *
     * @return the label given to the constructor
     */
    public String label() { return label; }
    /**
     * Returns the styling and sizing options.
     *
     * @return the props given to the constructor
     */
    public ButtonProps props() { return props; }
    /** Backend event entry point; client code declares callbacks through onClick. */
    public void dispatchClick() { onClick.run(); }
    /**
     * Backend event entry point; client code declares the action through onLongPress.
     *
     * @return {@code true} when there is an action and it did something
     */
    public boolean dispatchLongPress() { return onLongPress != null && onLongPress.getAsBoolean(); }
}
