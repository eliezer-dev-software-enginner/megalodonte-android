package megalodonte.v2;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import megalodonte.base.components.Component;
import megalodonte.base.state.ReadableState;

/**
 * Reactive list block rendered inside a {@code Column} or {@code Row}.
 * <p>
 * The component observes a {@link ReadableState} holding a list and maps every
 * item to a component. When the list changes, the Android runtime replaces the
 * views of this block and discards the previous subtree. The surrounding
 * layout, spacing and {@code fillWidth} rules stay the same as for
 * {@code Column.items(List, Function)} because the generated views are added
 * directly to the parent layout instead of a nested container.
 * </p>
 * <p>
 * The mapper must return a new component instance for each item. Reusing one
 * instance for two positions is rejected by the runtime, as for any other
 * component in the same tree.
 * </p>
 *
 * <h2>Example</h2>
 * <pre>{@code
 * ListState<String> names = ListState.ofEmpty();
 * new Column(new ColumnProps().fillWidth())
 *     .items(names, name -> new Button(name, new ButtonProps().fillWidth()));
 * }</pre>
 *
 * @param <T> item type held by the observed list
 */
public final class ForEach<T> extends Component implements megalodonte.base.state.ForEachState<T, Component> {

    private final ReadableState<List<T>> state;
    private final Function<T, ? extends Component> factory;
    private List<Component> components;

    /**
     * Maps the current list immediately, so the block can be mounted with its
     * initial items.
     *
     * @param state   observable list
     * @param factory builds one component per item
     */
    private ForEach(ReadableState<List<T>> state, Function<T, ? extends Component> factory) {
        this.state = Objects.requireNonNull(state);
        this.factory = Objects.requireNonNull(factory);
        this.components = map(state.get());
    }

    /**
     * Creates a reactive list block for the supplied state and mapper.
     *
     * @param state   observable list; may be a {@code ListState}, {@code State}
     *                or a derived state
     * @param factory builds one component per item
     * @param <T>     item type
     * @return a list block suitable for {@code Column} or {@code Row}
     */
    public static <T> ForEach<T> of(
            ReadableState<List<T>> state,
            Function<T, ? extends Component> factory) {
        return new ForEach<>(state, factory);
    }

    /** Returns the observed list state.
     * @return the state given to {@link #of}
     */
    public ReadableState<List<T>> state() {
        return state;
    }

    /**
     * Contract alias of {@link #state()}.
     *
     * @return the observed list state
     */
    @Override public ReadableState<List<T>> getState() { return state(); }

    /**
     * Returns the components mapped from the last observed list snapshot.
     * The returned list is an immutable copy.
     * @return the mapped components, in list order
     */
    public List<Component> components() {
        return List.copyOf(components);
    }

    /**
     * Contract alias of {@link #components()}.
     *
     * @return immutable copy of the mapped components
     */
    @Override public List<Component> getComponents() { return components(); }

    /**
     * Rebuilds the mapped components from the current list snapshot.
     * <p>
     * Called once for every notification of the observed state. Rebuilding is
     * unconditional because a notification is always a request to re-render:
     * {@code ListState} publishes a new list for list mutations and also
     * notifies through {@code refresh()} when an item was mutated in place.
     * </p>
     * <p>Only updates the declarative list; the runtime then asks the bridge
     * to replace the native views. Calling it directly does not update the
     * screen.</p>
     * @throws NullPointerException when the mapper returns {@code null}
     */
    public void refresh() {
        components = map(state.get());
    }

    /**
     * Exposes the mapped components as children so the runtime indexes and
     * mounts them inside the parent layout.
     *
     * @return immutable copy of the mapped components
     */
    @Override
    public List<Component> children() {
        return components();
    }

    /**
     * Applies the mapper to every item.
     *
     * @param items list snapshot; {@code null} is treated as an empty list
     * @return mutable list of new components, one per item
     * @throws NullPointerException when the mapper returns {@code null} for an item
     */
    private List<Component> map(List<T> items) {
        if (items == null) {
            return List.of();
        }
        List<Component> mapped = new ArrayList<>(items.size());
        for (T item : items) {
            mapped.add(Objects.requireNonNull(factory.apply(item),
                    "ForEach mapper returned null for item: " + item));
        }
        return mapped;
    }
}
