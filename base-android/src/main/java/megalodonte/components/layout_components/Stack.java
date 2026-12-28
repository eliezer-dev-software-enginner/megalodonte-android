package megalodonte.components.layout_components;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import megalodonte.base.components.Component;

/**
 * Layers children in a native frame. As on the desktop (JavaFX StackPane),
 * ordinary children are centered; {@link #alignTopLeft()} anchors them to the
 * top-left instead, and {@link #childInCorner} pins one child to a corner.
 * <p>
 * Each child keeps the size it requests (wrap content when it requests none). When an ordinary
 * Column, Row, Container or Stack child fills the width or height, the stack fills it too;
 * children are drawn in insertion order, so later ones cover earlier ones, and
 * the frame does not clip children that draw outside it (shadows, badges).
 */
public final class Stack extends Component {
    /**
     * Available positions for a corner overlay. "Left" and "right" map to the
     * Android START and END gravities, so they swap in right-to-left locales.
     */
    public enum Corner { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }
    /**
     * A child and its optional corner anchor, measured in dp.
     *
     * @param component the layered child
     * @param corner corner the child is pinned to, or {@code null} for an ordinary
     *               child that follows the stack alignment
     * @param margin distance in dp from both edges of the corner; 0 for ordinary children
     */
    public record Placement(Component component, Corner corner, int margin) { }

    private final List<Placement> placements = new ArrayList<>();
    private boolean alignTopLeft;

    /**
     * Anchors ordinary children to the top-left instead of centering them.
     * Corner children are not affected.
     *
     * @return this stack
     */
    public Stack alignTopLeft() { alignTopLeft = true; return this; }

    /**
     * Whether ordinary children are anchored to the top-left.
     *
     * @return {@code true} after {@link #alignTopLeft()}, {@code false} when centered
     */
    public boolean isAlignTopLeft() { return alignTopLeft; }

    /** Adds ordinary layered content.
     * @param children components in back-to-front order
     * @return this stack
     * @throws NullPointerException if any child is {@code null}; the ones before
     *         it have already been added
     */
    public Stack children(Component... children) {
        for (Component child : children) placements.add(new Placement(Objects.requireNonNull(child), null, 0));
        return this;
    }

    /** Anchors one component to a corner without changing the other children.
     * @param child overlay component
     * @param corner destination corner
     * @param margin distance in dp from both adjacent edges
     * @return this stack
     * @throws IllegalArgumentException if {@code margin} is negative
     * @throws NullPointerException if {@code child} or {@code corner} is {@code null}
     */
    public Stack childInCorner(Component child, Corner corner, int margin) {
        if (margin < 0) throw new IllegalArgumentException("Corner margin must be nonnegative");
        placements.add(new Placement(Objects.requireNonNull(child), Objects.requireNonNull(corner), margin));
        return this;
    }

    /**
     * Returns all placements for the Android renderer.
     *
     * @return an unmodifiable snapshot of the placements, back to front
     */
    public List<Placement> placements() { return List.copyOf(placements); }

    /**
     * Returns children for lifecycle cleanup and for indexing and binding by the runtime.
     *
     * @return all layered components, back to front, as an unmodifiable list
     */
    @Override public List<Component> children() {
        return placements.stream().map(Placement::component).toList();
    }
}
