package megalodonte.android.core;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.base.state.Subscription;
import megalodonte.base.theme.ThemeManager;
import megalodonte.components.Button;
import megalodonte.components.Text;
import megalodonte.components.Checkbox;
import megalodonte.components.Switch;
import megalodonte.components.ProgressBar;
import megalodonte.components.ResourceIcon;
import megalodonte.components.inputs.Input;
import megalodonte.ForEach;
import megalodonte.Show;

/**
 * Internal mounted tree. Screen authors never send native commands themselves.
 * <p>
 * One runtime lives for exactly one rendered tree: {@code Context} creates it
 * right after {@code ScreenComponent.render()} and closes it before the next
 * render, so a re-render always means "new runtime, new native views". While
 * it is open, the runtime
 * </p>
 * <ul>
 *   <li>indexes every component by {@link Component#bridgeId()} and checks the
 *       backend capabilities it needs;</li>
 *   <li>subscribes to the states that drive mounted values (Text, Input,
 *       Checkbox, Switch, ProgressBar, Show, spacers, ForEach) and forwards
 *       each change to the bridge as a fine-grained update, never as a new
 *       render of the screen;</li>
 *   <li>routes native events back to the component callbacks.</li>
 * </ul>
 * <p>
 * Threading: state listeners call the bridge synchronously, and the Android
 * bridge only accepts calls on the UI thread, so states bound to a mounted
 * tree must be changed on the UI thread.
 * </p>
 */
public final class BridgeRuntime implements AutoCloseable {
    private final NativeBridge bridge;
    private final Map<String, Component> components = new HashMap<>();
    private final Map<String, Subscription> subscriptions = new HashMap<>();
    private Subscription theme;
    private boolean closed;

    /**
     * Mounts {@code root} on {@code bridge} and starts the reactive bindings.
     * <p>
     * Order: index and validate the tree, mount the native views, subscribe to
     * {@link ThemeManager} (the bridge is restyled on every theme change), then
     * bind component states. Because {@code observe} delivers the current value
     * immediately, each bound value is pushed once right after mounting.
     * If any step fails the runtime closes itself, which also closes the
     * bridge, before rethrowing.
     * </p>
     *
     * @param bridge native bridge that renders the tree; owned by this runtime from now on
     * @param root   root component returned by {@code render()}
     * @throws IllegalArgumentException when a component instance appears twice
     *                                  in the tree
     * @throws RuntimeException         when the backend lacks a required
     *                                  capability or the bridge cannot mount the tree
     */
    public BridgeRuntime(NativeBridge bridge, Component root) {
        this.bridge = Objects.requireNonNull(bridge);
        index(Objects.requireNonNull(root));
        try {
            bridge.mount(root, this::dispatch);
            theme = ThemeManager.state().observe(value -> {
                if (!closed && value != null) bridge.applyTheme(value);
            });
            bindTree(root);
        } catch (RuntimeException error) {
            close();
            throw error;
        }
    }

    /**
     * Registers {@code component} and its descendants by id, requiring from the
     * backend contract the capability each component family needs.
     *
     * @param component subtree root to index
     * @throws IllegalArgumentException when the same instance (same id) is
     *                                  already indexed, i.e. reused in the tree
     */
    private void index(Component component) {
        if (component instanceof megalodonte.components.SpacerVertical || component instanceof megalodonte.components.SpacerHorizontal)
            bridge.contract().require(megalodonte.contracts.Capability.SPACING);
        if (component instanceof Input) bridge.contract().require(megalodonte.contracts.Capability.INPUT);
        if (component instanceof Checkbox) bridge.contract().require(megalodonte.contracts.Capability.CHECKBOX);
        if (component instanceof Switch) bridge.contract().require(megalodonte.contracts.Capability.SWITCH);
        if (component instanceof ProgressBar) bridge.contract().require(megalodonte.contracts.Capability.PROGRESS);
        if (component instanceof Show) bridge.contract().require(megalodonte.contracts.Capability.CONDITIONAL_RENDERING);
        if (component instanceof ForEach) bridge.contract().require(megalodonte.contracts.Capability.LIST_RENDERING);
        if (component instanceof megalodonte.components.Scroll) bridge.contract().require(megalodonte.contracts.Capability.SCROLL);
        if (component instanceof megalodonte.components.layout_components.Row) bridge.contract().require(megalodonte.contracts.Capability.ROW);
        if (component instanceof megalodonte.components.layout_components.Column) bridge.contract().require(megalodonte.contracts.Capability.COLUMN);
        if (component instanceof Text) bridge.contract().require(megalodonte.contracts.Capability.TEXT);
        if (component instanceof Button) bridge.contract().require(megalodonte.contracts.Capability.BUTTON);
        if (component instanceof ResourceIcon) bridge.contract().require(megalodonte.contracts.Capability.IMAGE);
        if (component instanceof megalodonte.components.layout_components.Container)
            bridge.contract().require(megalodonte.contracts.Capability.CONTAINER);
        if (components.putIfAbsent(component.bridgeId(), component) != null)
            throw new IllegalArgumentException("Component reused in the same tree: " + component.bridgeId());
        component.children().forEach(this::index);
    }

    /**
     * Binds {@code component} and, recursively, its descendants. For a
     * {@link ForEach} the descendants are its currently mapped components.
     *
     * @param component subtree root to bind
     */
    private void bindTree(Component component) {
        bind(component);
        if (component instanceof ForEach<?> forEach) {
            forEach.components().forEach(this::bindTree);
        } else {
            component.children().forEach(this::bindTree);
        }
    }

    /**
     * Subscribes to the state that drives one mounted component and forwards
     * its changes to the bridge. Components without reactive content are
     * skipped, and a component already bound is not bound twice. At most one
     * subscription is kept per id, so it can be closed when the component is
     * unmounted.
     *
     * @param component component to bind
     */
    private void bind(Component component) {
        String id = component.bridgeId();
        if (closed || subscriptions.containsKey(id)) return;
        Subscription binding;
        if (component instanceof Text text) {
            // Skips a Text unmounted by an earlier listener of the same change; see updateValue.
            binding = text.state() == null ? null : text.state().observe(value -> {
                if (components.containsKey(id)) setText(id, value);
            });
        } else if (component instanceof Input input) {
            binding = input.displayState().observe(value -> updateValue(id, value));
        } else if (component instanceof Checkbox checkbox) {
            binding = checkbox.state.observe(value -> updateValue(id, value));
        } else if (component instanceof Switch toggle) {
            binding = toggle.state().observe(value -> updateValue(id, value));
        } else if (component instanceof ProgressBar progress) {
            binding = progress.state.observe(value -> updateValue(id, value));
        } else if (component instanceof Show show) {
            binding = show.condition.observe(value -> updateShow(show, value));
        } else if (component instanceof megalodonte.components.Modal modal) {
            binding = modal.visible().observe(value -> updateValue(id, value));
        } else if (component instanceof megalodonte.components.PullToRefresh pull) {
            binding = pull.refreshing().observe(value -> updateValue(id, value));
        } else if (component instanceof megalodonte.components.SpacerVertical space) {
            binding = space.size.observe(value -> updateValue(id, value));
        } else if (component instanceof megalodonte.components.SpacerHorizontal space) {
            binding = space.size.observe(value -> updateValue(id, value));
        } else if (component instanceof ForEach<?> forEach) {
            // observe() delivers the current list immediately; the initial items
            // were already mounted by mount(), so skip that first notification.
            boolean[] initial = { true };
            binding = forEach.state().observe(ignored -> {
                if (initial[0]) { initial[0] = false; return; }
                refreshList(forEach);
            });
        } else {
            binding = null;
        }
        if (binding != null) subscriptions.put(id, binding);
    }

    /**
     * Re-maps a {@link ForEach} after its list changed and swaps its native
     * views. Only that block is rebuilt; the rest of the screen keeps its views.
     * <p>
     * Order matters: the bridge replaces the views first, then the previous
     * components are unbound and forgotten, and only then the new components
     * are indexed and bound. A mapper that returns cached instances therefore
     * still works, because their old ids are released before being indexed again.
     * </p>
     *
     * <p>
     * A list unmounted by an earlier listener of the same change is skipped: {@code State.set}
     * notifies a copy of its listeners, so closing this binding during that change does not
     * stop it. This happens when an item's own state removes the item from an outer list and
     * the item also has a list driven by that state, such as a checkbox label.
     * </p>
     *
     * @param forEach mounted list block whose state notified a change
     */
    private void refreshList(ForEach<?> forEach) {
        if (closed || !components.containsKey(forEach.bridgeId())) return;
        List<Component> previous = forEach.components();
        forEach.refresh();
        bridge.setChildren(forEach.bridgeId(), forEach.components());
        previous.forEach(this::unmount);
        List<Component> next = forEach.components();
        next.forEach(this::index);
        next.forEach(this::bindTree);
    }

    /**
     * Follows a {@link Show} condition: mounts the selected branch if this is the first time it
     * is needed, then switches the visibility. As in {@link #refreshList}, a block unmounted by an
     * earlier listener of the same change is skipped.
     *
     * @param show  mounted conditional block
     * @param value new condition value
     */
    private void updateShow(Show show, Boolean value) {
        if (closed || !components.containsKey(show.bridgeId())) return;
        Component built = show.buildActive();
        if (built != null) {
            bridge.setChildren(show.bridgeId(), show.children());
            index(built);
            bindTree(built);
        }
        updateValue(show.bridgeId(), value);
    }

    /**
     * Closes the subscriptions of {@code component} and its descendants and
     * removes them from the index. Native views are not touched here; the
     * bridge already discarded them.
     *
     * @param component subtree root that left the mounted tree
     */
    private void unmount(Component component) {
        Subscription binding = subscriptions.remove(component.bridgeId());
        if (binding != null) binding.close();
        if (component instanceof ForEach<?> forEach) forEach.components().forEach(this::unmount);
        else component.children().forEach(this::unmount);
        components.remove(component.bridgeId());
    }

    /**
     * Routes a native event to the target component. Unknown ids, unknown
     * event names and payloads of the wrong type are ignored, as are events
     * that arrive after {@link #close()}.
     * <p>
     * For an Input {@code "change"}, the value returned by the input's change
     * handler (which may reformat the text, e.g. a mask) is pushed back to the
     * native field; the bridge only rewrites the field when the text differs.
     * </p>
     *
     * @param event event reported by the bridge
     */
    private void dispatch(NativeBridge.Event event) {
        if (closed) return;
        Component target = components.get(event.componentId());
        if (target instanceof Button button && "click".equals(event.name())) button.dispatchClick();
        else if (target instanceof Input input) {
            if ("change".equals(event.name()) && event.value() instanceof String value)
                updateValue(input.bridgeId(), input.dispatchChange(value));
            else if ("enter".equals(event.name())) input.dispatchEnter();
            else if ("keyboardAction".equals(event.name()) && event.value() instanceof Runnable performDefaultAction)
                input.dispatchKeyboardAction(performDefaultAction);
        } else if (target instanceof Checkbox checkbox && "change".equals(event.name()) && event.value() instanceof Boolean value)
            checkbox.state.set(value);
        else if (target instanceof Switch toggle && "change".equals(event.name()) && event.value() instanceof Boolean value)
            toggle.dispatchChange(value);
    }

    /**
     * Forwards a value to the bridge unless the runtime is closed or the
     * component is no longer mounted.
     * <p>
     * {@code State.set} notifies a copy of its listeners, so a listener that
     * unmounts a component (for example by removing a list item when its
     * checkbox is cleared) does not stop that component's binding from
     * receiving the same change. The bridge no longer knows the id by then.
     * </p>
     *
     * @param id    id of the mounted component
     * @param value new value, see {@link NativeBridge#setValue}
     */
    private void updateValue(String id, Object value) {
        if (!closed && components.containsKey(id)) bridge.setValue(id, value);
    }

    /**
     * Replaces the text of a mounted {@link Text}. Does nothing after
     * {@link #close()}. Must run on the Android UI thread.
     *
     * @param id    {@link Component#bridgeId()} of a {@code Text} in this tree
     * @param value new text
     * @throws IllegalArgumentException when {@code id} is not a {@code Text} of this tree
     * @throws NullPointerException     when {@code value} is {@code null}, for
     *                                  example a text state that holds {@code null}
     */
    public void setText(String id, String value) {
        if (closed) return;
        if (!(components.get(id) instanceof Text)) throw new IllegalArgumentException("Not a Text: " + id);
        bridge.setText(id, Objects.requireNonNull(value));
    }

    /**
     * Stops all state and theme subscriptions, forgets the tree and closes the
     * bridge. Idempotent; events and state changes after this call are ignored.
     */
    @Override public void close() {
        if (closed) return;
        closed = true;
        subscriptions.values().forEach(Subscription::close);
        subscriptions.clear();
        if (theme != null) { theme.close(); theme = null; }
        components.clear();
        bridge.close();
    }
}
