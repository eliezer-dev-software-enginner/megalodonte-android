package megalodonte.components.layout_components;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import megalodonte.base.components.Component;
import megalodonte.base.state.ReadableState;
import megalodonte.props.RowProps;
import megalodonte.v2.ForEach;

/**
 * Horizontal layout rendered as a native {@code LinearLayout}: children are placed
 * left to right in insertion order, separated by {@code spacingOf}. The row
 * fills its parent's width by default; a child with {@code fillWidth()} takes
 * the remaining width (weight 1).
 * Static children are created once; use {@link #items(ReadableState, Function)}
 * for a list that re-creates its views when the data changes.
 */
public final class Row extends LinearComponent
        implements megalodonte.contracts.EmptyStateContract<Component, Row> {
    /** Creates an empty row with default {@link RowProps}. */
    public Row() { this(new RowProps()); }
    /**
     * Creates an empty row.
     *
     * @param props size, padding, spacing, alignment, background and click options
     * @throws NullPointerException if {@code props} is {@code null}
     */
    public Row(RowProps props) { super(props); }
    /**
     * Appends children at the end, in order.
     *
     * @param children children to append
     * @return this row, for chaining
     * @throws NullPointerException if any child is {@code null} (none is added then)
     */
    public Row children(Component... children) { append(children); return this; }
    /**
     * Appends one child at the end.
     *
     * @param child child to append
     * @return this row, for chaining
     * @throws NullPointerException if {@code child} is {@code null}
     */
    public Row c_child(Component child) { append(child); return this; }
    /**
     * Appends every component of a list once; later changes to the list are
     * not reflected.
     *
     * @param children children to append, in order
     * @return this row, for chaining
     * @throws NullPointerException if the list or one of its elements is {@code null};
     *         the elements before it have already been added
     */
    public Row items(List<? extends Component> children) { children.forEach(this::c_child); return this; }
    /**
     * Builds one child per item of a plain list, once. For data that changes
     * use the {@link ReadableState} overload instead.
     *
     * @param data items to render, in order
     * @param factory builds the component of one item; must return a new instance each time
     * @param <T> item type
     * @return this row, for chaining
     * @throws NullPointerException if {@code data} or a built component is {@code null}
     */
    public <T> Row items(List<T> data, Function<T, ? extends Component> factory) { data.forEach(item -> c_child(factory.apply(item))); return this; }

    /**
     * Renders a reactive list. The mapper runs again whenever {@code data}
     * changes, replacing only the views of this list inside the row.
     *
     * @param data    observable list, such as a {@code ListState}
     * @param factory builds one component per item; must return a new instance
     *                for each position
     * @param <T>     item type
     * @return this row, for chaining
     */
    public <T> Row items(ReadableState<List<T>> data, Function<T, ? extends Component> factory) {
        append(ForEach.of(data, factory));
        return this;
    }

    /**
     * Shows a placeholder while the last reactive list of this row is empty,
     * in the place of its items. The placeholder is removed when the first item
     * arrives and built again, as a new instance, whenever the list empties.
     * <pre>{@code
     * new Row()
     *     .items(documentos, doc -> card(doc))
     *     .whenEmpty(() -> cardSemDados());
     * }</pre>
     *
     * @param factory builds the placeholder; must return a new instance each call
     * @return this row, for chaining
     * @throws IllegalStateException if no {@code items(ReadableState, Function)}
     *         was declared before this call
     * @throws NullPointerException  if {@code factory} is {@code null}, or returns
     *         {@code null} while the list is empty
     */
    @Override
    public Row whenEmpty(Supplier<? extends Component> factory) { whenLastListEmpty(factory); return this; }

    /**
     * Returns the props with their concrete type.
     *
     * @return the row props
     */
    @Override public RowProps props() { return (RowProps) super.props(); }
}
