package megalodonte.components;
import java.util.List;
import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;

/**
 * Vertical scroll area with one child.
 * <p>
 * The child is laid out at full width and at least the viewport height.
 * Inside a {@code Column} the scroll area fills the column width. Content is
 * clipped to the scroll's own bounds so it never draws over its siblings.
 * </p>
 */
public final class Scroll extends Component {
    private final Component child;
    private State<Integer> scrollY;

    /**
     * Wraps {@code child} in a vertical scroll area.
     *
     * @param child scrollable content
     */
    public Scroll(Component child) { this.child = Objects.requireNonNull(child); }

    /**
     * Binds the vertical position (in dp) to {@code position}: scrolling updates
     * it and every render starts at its value. Keep the State as a field of the
     * screen so the position survives re-renders and back navigation.
     * <p>The value is in dp, not pixels: on a 3x screen a 300 px offset is
     * stored as 100. The saved position is applied after the first layout;
     * later writes to the state do not scroll the mounted view.</p>
     * @param position vertical offset in dp; written on every scroll
     * @return this scroll, for chaining
     */
    public Scroll scrollY(State<Integer> position) { scrollY = Objects.requireNonNull(position); return this; }

    /**
     * Returns the state bound with {@link #scrollY(State)}.
     *
     * @return the position state, or {@code null} when the position is not tracked
     */
    public State<Integer> scrollYState() { return scrollY; }

    /**
     * Exposes the content so the runtime mounts and binds it.
     *
     * @return a single-element list with the child
     */
    @Override public List<Component> children() { return List.of(child); }
}
