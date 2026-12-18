package megalodonte.components.layout_components;

import java.util.List;
import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.props.ContainerProps;

/**
 * Vertical layout with background options (image, gradient, theme colors);
 * see {@link ContainerProps}. Children stack top to bottom like in a
 * {@link Column}. Rendering it requires the backend's {@code CONTAINER} capability.
 */
public final class Container extends LinearComponent {
    /** Creates an empty container with default {@link ContainerProps} (transparent, wraps its content). */
    public Container() { this(new ContainerProps()); }
    /**
     * Creates an empty container.
     *
     * @param props size, padding, spacing and background options
     * @throws NullPointerException if {@code props} is {@code null}
     */
    public Container(ContainerProps props) { super(props); }
    /**
     * Appends children at the end, top to bottom.
     *
     * @param children children to append
     * @return this container, for chaining
     * @throws NullPointerException if any child is {@code null} (none is added then)
     */
    public Container children(Component... children) { append(children); return this; }
    /**
     * Appends one child at the end.
     *
     * @param child child to append
     * @return this container, for chaining
     * @throws NullPointerException if {@code child} is {@code null}
     */
    public Container c_child(Component child) { append(child); return this; }
    /**
     * Returns the props with their concrete type.
     *
     * @return the container props
     */
    @Override public ContainerProps props() { return (ContainerProps) super.props(); }
}
