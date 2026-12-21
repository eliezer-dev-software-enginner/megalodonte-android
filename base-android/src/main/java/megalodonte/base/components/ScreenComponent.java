package megalodonte.base.components;

import java.util.Map;

/**
 * A screen of an Android Megalodonte app: builds its component tree in
 * {@link #render()} and receives lifecycle callbacks from the context or the
 * router.
 * <p>
 * Lifecycle order: {@link #restoreState(Map)} (first screen only),
 * {@link #render()}, {@link #onMount()}; with the router, navigating away keeps
 * the instance ({@link #onHide()}) and coming back renders it again and calls
 * {@link #onShow()}; {@link #onDestroy()} ends it. All callbacks run on the
 * Android UI thread.
 * </p>
 */
public interface ScreenComponent extends megalodonte.contracts.ScreenComponentContract<Component> {

    /**
     * Builds a fresh component tree for this screen. The runtime calls it once
     * per mount, before {@link #onMount()} and before subscribing to the states
     * used by the tree. Keep domain side effects out of this method; change
     * state from callbacks or from {@link #onMount()}.
     * <p>It is called again, on the same instance, when the screen comes back
     * from the router's back stack and on {@code Context.refreshView()}; it
     * must return new component instances every time.</p>
     *
     * @return the root component of the tree
     */
    Component render();

    /**
     * Called once, immediately after {@link #render()} returned and the
     * platform mounted the tree. Consequently, {@code render()} runs before
     * this hook and is not called again when state changes.
     * <p>
     * The runtime is already subscribed to the rendered states when this method
     * runs, so state changes made here reach the mounted UI reactively. For
     * example, a {@code ListState} populated in {@code onMount()} updates a
     * reactive {@code Column.items(...)} without a new render.
     * </p>
     * <p>With the router it runs only the first time the instance is shown;
     * a return from the back stack calls {@link #onShow()} instead.</p>
     */
    default void onMount() { }

    /** Called when the screen is replaced or the host is destroyed.
     * <p>Release resources here (timers, listeners on long-lived objects). It
     * is also called when the Activity is recreated, e.g. on rotation; values
     * to keep across that belong in {@link #saveState()}.</p>
     */
    default void onDestroy() { }

    /**
     * Called when the router navigates away but keeps this screen alive on the
     * back stack: its views are released, its fields and states remain. The
     * next call is either {@link #onShow()} or {@link #onDestroy()}.
     */
    default void onHide() { }

    /**
     * Called when a screen kept alive by the router is shown again, right after
     * a new {@link #render()} of the same instance; {@link #onMount()} is not
     * called again.
     */
    default void onShow() { }

    /**
     * Returns the values that Android should retain when recreating this screen.
     * Keys and values must be non-null because the host stores them in a Bundle.
     * <p>Only the visible screen is asked; screens kept on the router's back
     * stack are not saved, and the stack itself is not restored.</p>
     *
     * @return values to hand to {@link #restoreState(Map)} after recreation;
     *         empty by default
     */
    default Map<String, String> saveState() { return Map.of(); }

    /**
     * Restores state immediately before the first {@link #render()} call.
     * The map itself is never null, but it is empty on a fresh launch and may
     * omit any optional key. Consequently, {@code state.get(key)} may return
     * null; use {@code getOrDefault}, {@code containsKey}, or another explicit
     * fallback instead of assuming that a saved value exists.
     *
     * @param state non-null, possibly empty values restored by the Android host
     */
    default void restoreState(Map<String, String> state) { }
}
