package megalodonte.android.core;

import java.util.List;
import java.util.function.Consumer;
import megalodonte.base.components.Component;
import megalodonte.base.theme.ThemeInterface;
import megalodonte.contracts.BackendContract;

/**
 * Commands flow to native UI; native events flow back through the supplied sink.
 * <p>
 * The bridge is the only layer that touches Android views. {@link BridgeRuntime}
 * drives it: it mounts a declarative tree once and then pushes fine-grained
 * updates ({@link #setText}, {@link #setValue}, {@link #setChildren}) when the
 * states bound to that tree change. Components are addressed by
 * {@link Component#bridgeId()}.
 * </p>
 * <p>
 * Threading: the Android implementation requires every command to run on the
 * Android main (UI) thread and throws {@link IllegalStateException} otherwise,
 * because Android views may only be touched by the thread that created them.
 * </p>
 */
public interface NativeBridge extends AutoCloseable {
    /**
     * Native interaction reported back to the runtime.
     * <p>
     * Names understood by {@link BridgeRuntime}: {@code "click"} (Button),
     * {@code "change"} (Input with a {@code String}, Checkbox and Switch with a
     * {@code Boolean}), {@code "enter"} and {@code "keyboardAction"} (Input; the
     * value of the latter is a {@link Runnable} that performs the platform's
     * default IME action). The Android bridge reports the Enter key through
     * {@code "keyboardAction"} only.
     * </p>
     *
     * @param componentId {@link Component#bridgeId()} of the component that produced the event
     * @param name        event name, see above
     * @param value       event payload, or {@code null} when the event carries none
     */
    record Event(String componentId, String name, Object value) {
        /**
         * Creates an event without payload, such as a button click.
         *
         * @param componentId id of the component that produced the event
         * @param name        event name
         */
        public Event(String componentId, String name) { this(componentId, name, null); }
    }

    /**
     * Builds the native views for {@code root} and shows them in the host,
     * replacing whatever this bridge mounted before (the Android
     * implementation closes the previous tree first).
     *
     * @param root   root of the declarative tree; every component in it must
     *               have a unique {@link Component#bridgeId()}
     * @param events sink that receives user interactions for the mounted tree;
     *               it stops receiving events after {@link #close()}
     * @throws IllegalArgumentException when the tree contains an unsupported
     *                                  component or a component instance twice
     */
    void mount(Component root, Consumer<Event> events);

    /**
     * Replaces the text shown by a mounted {@code Text} component.
     *
     * @param componentId id of a mounted {@code Text}
     * @param value       new text
     * @throws IllegalArgumentException when the id does not refer to a mounted {@code Text}
     */
    void setText(String componentId, String value);

    /**
     * Pushes a new state value to a mounted value-bearing component without
     * echoing it back as a {@code "change"} event.
     * <p>
     * Accepted pairs on Android: Input with {@code String}; Checkbox and Switch
     * with {@code Boolean} ({@code null} means unchecked); ProgressBar with an
     * {@code Integer} clamped to 0..100 ({@code null} means 0); Show with
     * {@code Boolean} (toggles which branch is visible); spacers with an
     * {@code Integer} size in dp (ignored for flexible spacers).
     * </p>
     *
     * @param componentId id of the mounted component
     * @param value       new value; its type must match the component
     * @throws IllegalArgumentException when the component is unknown or the
     *                                  value type does not fit it
     */
    void setValue(String componentId, Object value);
    /**
     * Replaces the native views generated for a reactive list block. The
     * bridge discards the previous subtree and creates the supplied components
     * in its place, keeping the list position inside the parent layout.
     * <p>
     * For a {@code Show} it only adds the branch that was built now: the supplied
     * list has every branch built so far and the mounted ones keep their views.
     * </p>
     *
     * @param componentId id of the mounted reactive list ({@code ForEach}) or {@code Show}
     * @param children    new mapped components, in display order, or the built branches
     */
    void setChildren(String componentId, List<Component> children);

    /**
     * Restyles the mounted views with a new theme (colors, typography), for
     * example after the user switches between light and dark mode.
     *
     * @param theme theme to apply; never {@code null}
     */
    void applyTheme(ThemeInterface theme);

    /**
     * Describes which component families this backend can render. The runtime
     * checks it while indexing a tree so that an unsupported component fails
     * before mounting rather than in the middle of view creation.
     *
     * @return the backend contract with its supported capabilities
     */
    BackendContract contract();

    /**
     * Releases the mounted views, listeners and per-component subscriptions
     * and stops forwarding events. The bridge may be mounted again afterwards.
     */
    @Override void close();
}
