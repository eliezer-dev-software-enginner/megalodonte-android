package megalodonte.v2;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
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
 *     .items(names, name -> new Button(name, new ButtonProps().fillWidth()))
 *     .whenEmpty(() -> new Text("Nenhum nome"));
 * }</pre>
 *
 * <p>With {@link #whenEmpty(Supplier)} the block shows a placeholder component
 * while the list is empty, in the same place as the items, and drops it as soon
 * as the first item arrives.</p>
 *
 * @param <T> item type held by the observed list
 */
public final class ForEach<T> extends Component implements megalodonte.base.state.ForEachState<T, Component> {

    private final ReadableState<List<T>> state;
    private final Function<T, ? extends Component> factory;
    /** Builds the placeholder shown while the list is empty; {@code null} shows nothing. */
    private Supplier<? extends Component> emptyFactory;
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

    /**
     * Shows a placeholder while the list is empty. The placeholder takes the
     * place of the items inside the parent {@code Column} or {@code Row}, and
     * is discarded when the list gets its first item. The factory runs again
     * every time the list becomes empty, so it must return a new instance each
     * call, like the item mapper. Calling it again replaces the previous factory.
     * <p>Declare it before the screen is mounted: the current snapshot is
     * mapped again right away, but a block that is already on screen only
     * shows the placeholder at the next change of the list.</p>
     *
     * @param factory builds the component shown while the list is empty
     * @return this block, for chaining
     * @throws NullPointerException if {@code factory} is {@code null}, or if it
     *         returns {@code null} while the current list is empty
     */
    public ForEach<T> whenEmpty(Supplier<? extends Component> factory) {
        this.emptyFactory = Objects.requireNonNull(factory);
        this.components = map(state.get());
        return this;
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
     * Returns the components mapped from the last observed list snapshot, or
     * the single placeholder of {@link #whenEmpty(Supplier)} when the list is empty.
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
     * Applies the mapper to every item, or builds the placeholder when the
     * list is empty and {@link #whenEmpty(Supplier)} was declared.
     *
     * @param items list snapshot; {@code null} is treated as an empty list
     * @return list of new components, one per item, or the single placeholder
     * @throws NullPointerException when the mapper returns {@code null} for an
     *         item, or the placeholder factory returns {@code null}
     */
    private List<Component> map(List<T> items) {
        if (items == null || items.isEmpty()) {
            if (emptyFactory == null) return List.of();
            return List.of(Objects.requireNonNull(emptyFactory.get(),
                    "ForEach whenEmpty factory returned null"));
        }
        List<Component> mapped = new ArrayList<>(items.size());
        for (T item : items) {
            mapped.add(Objects.requireNonNull(factory.apply(item),
                    "ForEach mapper returned null for item: " + item));
        }
        return mapped;
    }
}
