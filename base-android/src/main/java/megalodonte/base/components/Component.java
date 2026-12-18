package megalodonte.base.components;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Declarative component; native identity is allocated by the framework.
 * <p>
 * A component is a plain description of UI. The Android bridge turns it into
 * views when a screen is mounted and keys those views by {@link #bridgeId()}.
 * A component instance may appear only once in a mounted tree; build a new
 * instance for every position.
 * </p>
 */
public abstract class Component implements megalodonte.contracts.ComponentContract<Component> {
    private static final AtomicLong nextId = new AtomicLong();
    private final String id = "component-" + nextId.incrementAndGet();
    /**
     * Returns the identity used by the runtime and the bridge to address this
     * component's native view and to route its events.
     *
     * @return a process-unique id such as {@code "component-12"}, assigned at
     *         construction from a global counter and never reused
     */
    public final String bridgeId() { return id; }
    /**
     * Returns the nested components that the runtime indexes, binds and
     * mounts together with this one. Containers override it; leaf
     * components have none.
     *
     * @return the child components in display order; empty by default
     */
    public List<Component> children() { return List.of(); }

    /**
     * Binds this component to {@code ref}, making it reachable from the screen
     * or view model that created the tree.
     * <p>
     * The reference is assigned while the tree is composed, before the bridge
     * mounts it. It exposes the declarative component, not the native view.
     * </p>
     *
     * @param ref the reference that receives this component
     * @param <T> component type expected by the reference
     * @return this component for chaining
     */
    @SuppressWarnings("unchecked")
    public <T extends Component> Component ref(Ref<T> ref) {
        return ref((megalodonte.contracts.RefContract<T>) ref);
    }

    /**
     * Stores this component in a platform-neutral reference. The cast to
     * {@code T} is unchecked: binding a reference of the wrong component type
     * fails later, when the holder's value is read as {@code T}.
     *
     * @param ref the reference that receives this component
     * @param <T> component type expected by the reference
     * @return this component for chaining
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T extends Component> Component ref(megalodonte.contracts.RefContract<T> ref) {
        ref.setCurrent((T) this);
        return this;
    }
}
