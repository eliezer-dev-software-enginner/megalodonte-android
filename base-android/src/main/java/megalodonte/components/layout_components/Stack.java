package megalodonte.components.layout_components;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import megalodonte.base.components.Component;

/**
 * Layers children in a native frame. As on the desktop (JavaFX StackPane),
 * ordinary children are centered; {@link #alignTopLeft()} anchors them to the
 * top-left instead, and {@link #childInCorner} pins one child to a corner.
 */
public final class Stack extends Component {
    /** Available positions for a corner overlay. */
    public enum Corner { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }
    /** A child and its optional corner anchor, measured in dp. */
    public record Placement(Component component, Corner corner, int margin) { }

    private final List<Placement> placements = new ArrayList<>();
    private boolean alignTopLeft;

    /** Anchors ordinary children to the top-left instead of centering them. @return this stack */
    public Stack alignTopLeft() { alignTopLeft = true; return this; }

    /** Whether ordinary children are anchored to the top-left. @return false when centered */
    public boolean isAlignTopLeft() { return alignTopLeft; }

    /** Adds ordinary layered content.
     * @param children components in back-to-front order
     * @return this stack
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
     */
    public Stack childInCorner(Component child, Corner corner, int margin) {
        if (margin < 0) throw new IllegalArgumentException("Corner margin must be nonnegative");
        placements.add(new Placement(Objects.requireNonNull(child), Objects.requireNonNull(corner), margin));
        return this;
    }

    /** Returns all placements for the Android renderer. @return back-to-front placements */
    public List<Placement> placements() { return List.copyOf(placements); }

    /** Returns children for lifecycle cleanup. @return all layered components */
    @Override public List<Component> children() {
        return placements.stream().map(Placement::component).toList();
    }
}
