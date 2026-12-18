package megalodonte.components;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import megalodonte.props.GridFlowProps;

/**
 * Fixed-size native grid that wraps cells according to available width.
 * <p>
 * Every child is measured to exactly the tile size from the props (120 x 80
 * dp when unset). The number of columns is how many tiles plus horizontal
 * gaps fit in the width, at least one: with 360 dp available, 120 dp tiles
 * and an 8 dp gap, {@code (360 + 8) / (120 + 8) = 2} columns. Children are
 * fixed when the grid is built; it is not reactive.
 * </p>
 */
public final class GridFlow extends megalodonte.base.components.Component {
    private final GridFlowProps props;
    private final List<megalodonte.base.components.Component> children = new ArrayList<>();
    /** Creates an empty grid with default tile size and spacing. */
    public GridFlow() { this(new GridFlowProps()); }
    /**
     * Creates an empty grid.
     *
     * @param props tile size, spacing, minimum width and centering, in dp
     */
    public GridFlow(GridFlowProps props) { this.props = Objects.requireNonNull(props); }
    /**
     * Appends one cell.
     *
     * @param child cell content; resized to the tile size
     * @return this grid, for chaining
     */
    public GridFlow child(megalodonte.base.components.Component child) {
        children.add(Objects.requireNonNull(child)); return this;
    }
    /**
     * Appends one cell per item, in iteration order. The items are read once;
     * later changes to the collection are not reflected.
     *
     * @param items    data to render
     * @param renderer builds a new component for each item
     * @param <T>      item type
     * @return this grid, for chaining
     */
    public <T> GridFlow items(Iterable<T> items, java.util.function.Function<T, ? extends megalodonte.base.components.Component> renderer) {
        for (T item : items) child(renderer.apply(item));
        return this;
    }
    /**
     * Returns the layout options.
     *
     * @return the props given to the constructor
     */
    public GridFlowProps props() { return props; }
    /**
     * Returns the cells in insertion order.
     *
     * @return an immutable copy of the cells
     */
    @Override public List<megalodonte.base.components.Component> children() { return List.copyOf(children); }
}
