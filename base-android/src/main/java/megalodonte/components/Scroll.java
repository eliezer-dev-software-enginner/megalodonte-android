package megalodonte.components;
import java.util.List;
import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;

/** Vertical scroll area with one child. */
public final class Scroll extends Component {
    private final Component child;
    private State<Integer> scrollY;

    public Scroll(Component child) { this.child = Objects.requireNonNull(child); }

    /**
     * Binds the vertical position (in dp) to {@code position}: scrolling updates
     * it and every render starts at its value. Keep the State as a field of the
     * screen so the position survives re-renders and back navigation.
     */
    public Scroll scrollY(State<Integer> position) { scrollY = Objects.requireNonNull(position); return this; }

    public State<Integer> scrollYState() { return scrollY; }

    @Override public List<Component> children() { return List.of(child); }
}
