package megalodonte.application;

import java.util.Map;
import java.util.Objects;
import megalodonte.android.core.BridgeRuntime;
import megalodonte.android.core.NativeBridge;
import megalodonte.base.components.ScreenComponent;

/**
 * Application context supplied by the platform host.
 * <p>
 * Created by {@link MegalodonteApp#launch} for one Activity instance and closed
 * when that Activity is destroyed. It owns the visible screen and the
 * {@link BridgeRuntime} that keeps the screen's states in sync with native
 * views. Every screen change closes the current runtime and builds a new one
 * from a fresh {@code render()}; state changes inside a mounted screen do not
 * re-render it, they are pushed to the affected views only.
 * </p>
 * <p>
 * Threading: all methods must run on the Android UI thread, because they
 * render or update views through the bridge, which rejects other threads.
 * </p>
 */
public final class Context implements AutoCloseable {
    private final NativeBridge bridge;
    private final Map<String, String> restoredState;
    private final java.util.List<Runnable> cleanups = new java.util.ArrayList<>();
    private ScreenComponent screen;
    private BridgeRuntime runtime;
    private boolean closed;
    private java.util.function.Consumer<MegalodonteApp.Event> events = event -> {};

    /**
     * Replaces the application event listener; used by the
     * {@code MegalodonteApp.run(..., events)} overloads.
     *
     * @param handler receives {@link MegalodonteApp.Event}s such as
     *                {@code CloseRequest}
     */
    void setEventHandler(java.util.function.Consumer<MegalodonteApp.Event> handler) { events = Objects.requireNonNull(handler); }

    /**
     * Creates the context for one Activity instance. Only
     * {@link MegalodonteApp#launch} calls it.
     *
     * @param bridge        native bridge that renders every screen of this context
     * @param restoredState values saved by the previous Activity instance (empty
     *                      on a fresh launch); copied, and handed to the first
     *                      screen only
     */
    Context(NativeBridge bridge, Map<String, String> restoredState) {
        this.bridge = Objects.requireNonNull(bridge);
        this.restoredState = Map.copyOf(restoredState);
    }

    private megalodonte.base.route.RouterBase router;
    private java.util.function.Consumer<Boolean> backListener = available -> {};
    private boolean backAvailable;

    /**
     * Binds a router to this context, as on desktop:
     * {@code context.useRouter(new Router(table)).start()}.
     * <p>
     * From now on the system Back action is offered to this router
     * ({@link #handleBack()}). Nothing is shown until
     * {@link RouterBuilder#start()} is called.
     * </p>
     * @param router router that will mount the screens
     * @return a builder whose {@link RouterBuilder#start()} shows the entrypoint
     */
    public RouterBuilder useRouter(megalodonte.base.route.RouterBase router) {
        this.router = Objects.requireNonNull(router);
        router.bind(this);
        return new RouterBuilder(router);
    }

    /** Result of {@link #useRouter}; same shape as the desktop builder. */
    public static final class RouterBuilder {
        private final megalodonte.base.route.RouterBase router;

        /**
         * Wraps the router just bound by {@link Context#useRouter}.
         *
         * @param router bound router
         */
        RouterBuilder(megalodonte.base.route.RouterBase router) { this.router = router; }

        /**
         * Shows the router's entrypoint with an empty back stack. Must be
         * called inside the launch {@code main} so that the Activity has a
         * screen when {@link MegalodonteApp#launch} returns.
         */
        public void start() { router.start(); }
    }

    /**
     * Handles the system Back action: the router returns to the previous
     * route. Called by the platform host.
     * @return false when there is nothing to go back to, so the host applies
     *         the platform default
     */
    public boolean handleBack() { return router != null && router.back(); }

    /**
     * Router hook: tells the host whether Back has a destination. The value is
     * remembered so that a listener registered later receives it at once.
     *
     * @param available {@code true} when the back stack is not empty
     */
    public void backAvailabilityChanged(boolean available) {
        backAvailable = available;
        backListener.accept(available);
    }

    /**
     * Host hook: notified whenever Back starts or stops having a destination.
     * The Android Activity uses it to register its predictive-back callback
     * only while the router can go back, so that on the first screen the
     * system default (leaving the app) applies.
     *
     * @param listener receives the current availability immediately and then
     *                 every change; replaces any previous listener
     */
    public void onBackAvailabilityChanged(java.util.function.Consumer<Boolean> listener) {
        backListener = Objects.requireNonNull(listener);
        listener.accept(backAvailable);
    }

    /** Registers cleanup to run when this context closes.
     * <p>Cleanups run in reverse registration order (last registered first),
     * before the current screen is destroyed. A failing cleanup does not stop
     * the others; the first failure is rethrown by {@link #close(boolean)} with
     * later ones attached as suppressed exceptions.</p>
     * @param cleanup cleanup action
     */
    public void onClose(Runnable cleanup) { cleanups.add(Objects.requireNonNull(cleanup)); }

    /**
     * Replaces the visible screen without a router: the previous runtime is
     * closed, the previous screen receives {@code onDestroy}, and
     * {@code screen} is rendered and receives {@code onMount}.
     * <p>
     * The first screen of the context also receives the Activity state saved
     * before a recreation ({@code restoreState}) before its first render.
     * Using this while a router is active bypasses the router's back stack.
     * </p>
     *
     * @param screen screen to show
     * @throws IllegalStateException when the context is already closed
     */
    public void useView(ScreenComponent screen) {
        if (closed) throw new IllegalStateException("Application is closed");
        Objects.requireNonNull(screen);
        // The initial screen receives Activity state before its first render.
        if (this.screen == null) screen.restoreState(restoredState);
        if (runtime != null) runtime.close();
        if (this.screen != null) this.screen.onDestroy();
        runtime = null;
        this.screen = screen;
        runtime = new BridgeRuntime(bridge, screen.render());
        screen.onMount();
    }

    /** Re-renders the current screen without calling mount/destroy hooks.
     * <p>Falls back to {@link #useView(ScreenComponent)} when no screen is mounted yet.</p>
     * <p>The native views are rebuilt from a new {@code render()}; the screen
     * instance keeps its fields and states. If a different instance is passed,
     * it simply takes the place of the current one: neither screen receives a
     * lifecycle callback.</p>
     * @param screen screen component to render in place
     * @throws IllegalStateException when the context is already closed
     */
    public void updateView(ScreenComponent screen) {
        if (closed) throw new IllegalStateException("Application is closed");
        Objects.requireNonNull(screen);
        if (this.screen == null) {
            useView(screen);
            return;
        }
        if (runtime != null) runtime.close();
        runtime = null;
        this.screen = screen;
        runtime = new BridgeRuntime(bridge, screen.render());
    }
    /**
     * Router hook: replaces the visible screen. The current screen is destroyed
     * ({@code onDestroy}) or kept alive ({@code onHide}); the next one is
     * rendered and receives {@code onMount} the first time it is shown, or
     * {@code onShow} when it was kept alive.
     * <p>Order: {@code restoreState} (only for the very first screen of the
     * context), close the old runtime, {@code onHide}/{@code onDestroy} of the
     * previous screen, {@code render()} of {@code next}, then
     * {@code onMount}/{@code onShow}. Showing the same instance again only
     * re-renders it, without hiding or destroying it.</p>
     * @param next screen to show
     * @param keepCurrent keep the current screen alive instead of destroying it
     * @param firstShow whether {@code next} was never shown before
     * @throws IllegalStateException when the context is already closed
     */
    public void showView(ScreenComponent next, boolean keepCurrent, boolean firstShow) {
        if (closed) throw new IllegalStateException("Application is closed");
        Objects.requireNonNull(next);
        if (firstShow && this.screen == null) next.restoreState(restoredState);
        if (runtime != null) runtime.close();
        runtime = null;
        ScreenComponent previous = this.screen;
        if (previous != null && previous != next) {
            if (keepCurrent) previous.onHide(); else previous.onDestroy();
        }
        this.screen = next;
        runtime = new BridgeRuntime(bridge, next.render());
        if (firstShow) next.onMount(); else next.onShow();
    }

    /**
     * Re-renders whatever screen is mounted (for example after a theme change); no-op before the first screen.
     * <p>Same as {@link #updateView(ScreenComponent)} with the current screen:
     * new {@code render()} and new native views, no lifecycle callbacks. Useful
     * when the tree depends on plain fields rather than on states.</p>
     */
    public void refreshView() {
        if (screen != null) updateView(screen);
    }

    /**
     * Collects the state that the host stores in the Activity Bundle before a
     * recreation (rotation, process death). Only the visible screen is asked;
     * screens kept on a router back stack are not saved.
     *
     * @return an immutable copy of the visible screen's {@code saveState()}, or
     *         an empty map when no screen is mounted
     */
    public Map<String, String> saveState() { return screen == null ? Map.of() : Map.copyOf(screen.saveState()); }

    /**
     * Instantiates {@code screen} through its public no-argument constructor
     * and shows it with {@link #useView(ScreenComponent)}.
     *
     * @param screen screen class with an accessible no-argument constructor
     * @throws IllegalArgumentException when the class cannot be instantiated
     * @throws IllegalStateException    when the context is already closed
     */
    public void useView(Class<? extends ScreenComponent> screen) {
        try { useView(screen.getDeclaredConstructor().newInstance()); }
        catch (ReflectiveOperationException error) { throw new IllegalArgumentException("Cannot instantiate screen: " + screen.getName(), error); }
    }

    /**
     * Tells {@link MegalodonteApp#launch} whether the launch code mounted a
     * screen; launching without one is an error.
     *
     * @return {@code true} when a runtime is mounted
     */
    boolean hasView() { return runtime != null; }

    /**
     * Exposes what the native backend can render, so that code can adapt to
     * an older or partial backend.
     *
     * @return the bridge's backend contract
     */
    public megalodonte.contracts.BackendContract backendContract() { return bridge.contract(); }

    /**
     * Closes the context and reports {@link MegalodonteApp.Event#CloseRequest};
     * same as {@code close(true)}.
     */
    @Override public void close() {
        close(true);
    }

    /**
     * Shuts the context down. Idempotent.
     * <p>Order: {@link #onClose} cleanups in reverse order (the router uses one
     * to destroy the screens on its back stack), close the runtime (or the
     * bare bridge when nothing was mounted), {@code onDestroy} of the visible
     * screen, then the optional {@code CloseRequest} event. After this call
     * {@code useView}, {@code updateView} and {@code showView} throw
     * {@link IllegalStateException} and {@link #refreshView()} does nothing.</p>
     *
     * @param closeRequest whether to emit {@link MegalodonteApp.Event#CloseRequest};
     *                     the Activity passes {@code isFinishing()}, so a
     *                     recreation (e.g. rotation) does not report a close
     * @throws RuntimeException the first exception thrown by a cleanup, with
     *                          later ones suppressed; it is rethrown only after
     *                          the shutdown completed
     */
    public void close(boolean closeRequest) {
        if (closed) return;
        closed = true;
        RuntimeException failure = null;
        for (int i = cleanups.size() - 1; i >= 0; i--) {
            try { cleanups.get(i).run(); }
            catch (RuntimeException error) { if (failure == null) failure = error; else failure.addSuppressed(error); }
        }
        cleanups.clear();
        if (runtime != null) runtime.close();
        else bridge.close();
        if (screen != null) screen.onDestroy();
        runtime = null;
        screen = null;
        if (closeRequest) events.accept(MegalodonteApp.Event.CloseRequest);
        if (failure != null) throw failure;
    }
}
