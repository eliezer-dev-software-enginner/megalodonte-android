package megalodonte.components.layout_components;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import megalodonte.base.components.Component;
import megalodonte.props.LayoutProps;
import megalodonte.v2.ForEach;

/**
 * Base of the layouts rendered as a native {@code LinearLayout}: {@link Row}
 * (horizontal) and {@link Column} and {@link Container} (vertical). It keeps
 * the ordered children and the {@link LayoutProps} that control size,
 * padding, spacing, alignment and background. A {@code ForEach} child is
 * expanded inline into the parent layout and re-created when its list changes.
 */
public abstract class LinearComponent extends Component {
    private final List<Component> children = new ArrayList<>();
    private final LayoutProps<?> props;
    /**
     * Creates the layout with its props.
     *
     * @param props layout options of the concrete subclass
     * @throws NullPointerException if {@code props} is {@code null}
     */
    protected LinearComponent(LayoutProps<?> props) { this.props = Objects.requireNonNull(props); }
    /**
     * Appends children at the end, in order. All-or-nothing: if any element
     * is {@code null}, none is added.
     *
     * @param components children to append
     * @throws NullPointerException if the array or any element is {@code null}
     */
    protected void append(Component... components) { children.addAll(List.of(components)); }
    /**
     * Gives the last reactive list of this layout a placeholder for when it is
     * empty. Only a list declared with {@code items(ReadableState, Function)}
     * qualifies; children declared after it do not matter.
     *
     * @param factory builds the placeholder; see {@link ForEach#whenEmpty(Supplier)}
     * @throws IllegalStateException if no reactive list was declared before
     * @throws NullPointerException  if {@code factory} is {@code null}
     */
    protected void whenLastListEmpty(Supplier<? extends Component> factory) {
        Objects.requireNonNull(factory);
        for (int i = children.size() - 1; i >= 0; i--) {
            if (children.get(i) instanceof ForEach<?> forEach) {
                forEach.whenEmpty(factory);
                return;
            }
        }
        throw new IllegalStateException(
                "whenEmpty needs a reactive list: declare items(ReadableState, Function) before it");
    }
    /**
     * Returns the children in display order, used by the renderer and the runtime.
     *
     * @return an unmodifiable snapshot of the children
     */
    @Override public List<Component> children() { return List.copyOf(children); }
    /**
     * Returns the layout options; subclasses narrow the return type.
     *
     * @return the props given to the constructor
     */
    public LayoutProps<?> props() { return props; }
}
