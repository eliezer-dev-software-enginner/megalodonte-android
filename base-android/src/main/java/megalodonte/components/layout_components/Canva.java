package megalodonte.components.layout_components;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.props.CanvaProps;

/**
 * Free-positioned children, with coordinates in platform scale units.
 * <p>
 * On Android the surface is a {@code FrameLayout} and the units are dp: each
 * child is offset from the top-left corner of the content area (inside the
 * padding) by its x/y margins, converted with the display density. Children
 * keep their own size; nested layouts ({@code Column}, {@code Row},
 * {@code Container}) use the width and height of their props, so
 * {@code fillWidth()} spans the whole canvas. Children are drawn in insertion
 * order, so later ones overlap earlier ones. The list is static: children are
 * not re-created after mounting.
 */
public final class Canva extends Component {
    /**
     * A child and its position on the canvas.
     *
     * @param component the positioned child
     * @param x distance in dp from the left edge of the content area
     * @param y distance in dp from the top edge of the content area
     */
    public record Placement(Component component, double x, double y) { }
    private final CanvaProps props;
    private final List<Placement> placements = new ArrayList<>();
    /** Creates an empty canvas with default {@link CanvaProps} (wraps its content). */
    public Canva() { this(new CanvaProps()); }
    /**
     * Creates an empty canvas.
     *
     * @param props size, background, border and click options
     * @throws NullPointerException if {@code props} is {@code null}
     */
    public Canva(CanvaProps props) { this.props = Objects.requireNonNull(props); }
    /**
     * Adds a child at the top-left corner (0, 0).
     *
     * @param component child to add
     * @return this canvas, for chaining
     * @throws NullPointerException if {@code component} is {@code null}
     */
    public Canva child(Component component) { return child(component, 0, 0); }
    /**
     * Adds a child at the given position. Negative values are accepted and
     * move the child partly outside the content area.
     *
     * @param component child to add
     * @param x horizontal offset in dp from the left of the content area
     * @param y vertical offset in dp from the top of the content area
     * @return this canvas, for chaining
     * @throws NullPointerException if {@code component} is {@code null}
     */
    public Canva child(Component component, double x, double y) {
        placements.add(new Placement(Objects.requireNonNull(component), x, y));
        return this;
    }
    /**
     * Adds several children, all at (0, 0), in back-to-front order.
     *
     * @param components children to add
     * @return this canvas, for chaining
     * @throws NullPointerException if any component is {@code null}; the ones
     *         before it have already been added
     */
    public Canva children(Component... components) {
        for (Component component : components) child(component);
        return this;
    }
    /**
     * Returns the props read by the renderer.
     *
     * @return the canvas props
     */
    public CanvaProps props() { return props; }
    /**
     * Returns the children with their positions, read by the renderer.
     *
     * @return an unmodifiable snapshot in insertion (back-to-front) order
     */
    public List<Placement> placements() { return List.copyOf(placements); }
    /**
     * Returns the children without positions, used by the runtime to index,
     * bind and clean up the subtree.
     *
     * @return an unmodifiable list of the placed components, in insertion order
     */
    @Override public List<Component> children() {
        return placements.stream().map(Placement::component).toList();
    }
}
