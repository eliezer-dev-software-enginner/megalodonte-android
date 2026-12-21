package megalodonte.components.layout_components;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.props.FlowRowProps;

/**
 * Children flow horizontally and wrap according to the native measured width.
 * <p>
 * Lines are filled left to right with {@code spacingOf} between items and
 * {@code verticalSpacing} between lines; see {@link FlowRowProps}. The list is
 * static: a reactive {@code ForEach} is not supported here (only directly
 * inside a {@code Column} or {@code Row}).
 */
public final class FlowRow extends Component {
    private final FlowRowProps props;
    private final List<Component> children = new ArrayList<>();
    /** Creates an empty flow with default {@link FlowRowProps} (wraps its content). */
    public FlowRow() { this(new FlowRowProps()); }
    /**
     * Creates an empty flow.
     *
     * @param props size, spacing, padding, background and click options
     * @throws NullPointerException if {@code props} is {@code null}
     */
    public FlowRow(FlowRowProps props) { this.props = Objects.requireNonNull(props); }
    /**
     * Appends one child at the end of the flow.
     *
     * @param child child to append
     * @return this flow, for chaining
     * @throws NullPointerException if {@code child} is {@code null}
     */
    public FlowRow child(Component child) { children.add(Objects.requireNonNull(child)); return this; }
    /**
     * Alias of {@link #child(Component)}, kept for API parity with other backends.
     *
     * @param child child to append
     * @return this flow, for chaining
     * @throws NullPointerException if {@code child} is {@code null}
     */
    public FlowRow r_child(Component child) { return child(child); }
    /**
     * Appends several children in order.
     *
     * @param values children to append
     * @return this flow, for chaining
     * @throws NullPointerException if any child is {@code null} (none is added then)
     */
    public FlowRow children(Component... values) { children.addAll(List.of(values)); return this; }
    /**
     * Appends every component of a list in order. Unlike the other adders it
     * does not reject {@code null} elements here; a {@code null} only fails
     * later, when {@link #children()} is called (e.g. when the tree is mounted).
     *
     * @param values children to append
     * @return this flow, for chaining
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public FlowRow items(List<? extends Component> values) { children.addAll(values); return this; }
    /**
     * Returns the props read by the renderer.
     *
     * @return the flow props
     */
    public FlowRowProps props() { return props; }
    /**
     * Returns the children in display order.
     *
     * @return an unmodifiable snapshot of the children
     */
    @Override public List<Component> children() { return List.copyOf(children); }
}
