package megalodonte.components;

import java.util.Objects;
import java.util.function.Consumer;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;
import megalodonte.props.SwitchProps;

/** A native on/off control bound bidirectionally to a boolean state. */
public final class Switch extends Component {
    private final String accessibleLabel;
    private final State<Boolean> state;
    private final SwitchProps props;
    private Consumer<Boolean> onCheckedChange = ignored -> { };

    /**
     * Creates a switch with default styling.
     *
     * @param accessibleLabel text shown next to the switch and announced by
     *                        screen readers ({@code contentDescription})
     * @param state           checked value; {@code null} shows off
     * @throws IllegalArgumentException when {@code accessibleLabel} is null or blank
     */
    public Switch(String accessibleLabel, State<Boolean> state) {
        this(accessibleLabel, state, new SwitchProps());
    }

    /**
     * Creates a switch with custom label styling.
     *
     * @param accessibleLabel text shown next to the switch and announced by
     *                        screen readers ({@code contentDescription})
     * @param state           checked value; {@code null} shows off. Changing it
     *                        moves the mounted switch without calling
     *                        {@link #onCheckedChange(Consumer)}
     * @param props           label text color and size
     * @throws IllegalArgumentException when {@code accessibleLabel} is null or blank
     */
    public Switch(String accessibleLabel, State<Boolean> state, SwitchProps props) {
        if (accessibleLabel == null || accessibleLabel.isBlank()) {
            throw new IllegalArgumentException("accessibleLabel must not be blank");
        }
        this.accessibleLabel = accessibleLabel;
        this.state = Objects.requireNonNull(state, "state");
        this.props = Objects.requireNonNull(props, "props");
    }

    /**
     * Returns the visible and spoken label.
     *
     * @return the non-blank label
     */
    public String accessibleLabel() { return accessibleLabel; }
    /**
     * Returns the checked state.
     *
     * @return the state given to the constructor
     */
    public State<Boolean> state() { return state; }
    /**
     * Returns the label styling.
     *
     * @return the props given to the constructor
     */
    public SwitchProps props() { return props; }

    /** Runs after a user interaction changes the checked state.
     * Programmatic state changes do not trigger it.
     * @param handler receives the new value, after the state was updated
     * @return this switch, for chaining
     */
    public Switch onCheckedChange(Consumer<Boolean> handler) {
        onCheckedChange = Objects.requireNonNull(handler, "handler");
        return this;
    }

    /**
     * Renderer entry point for a user toggle: writes the state first, then
     * calls the {@link #onCheckedChange(Consumer)} handler.
     *
     * @param currentState new checked value chosen by the user
     */
    public void dispatchChange(boolean currentState) {
        state.set(currentState);
        onCheckedChange.accept(currentState);
    }
}
