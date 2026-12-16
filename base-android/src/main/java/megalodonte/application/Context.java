package megalodonte.application;

import java.util.Map;
import java.util.Objects;
import megalodonte.android.core.BridgeRuntime;
import megalodonte.android.core.NativeBridge;
import megalodonte.base.components.ScreenComponent;

/** Application context supplied by the platform host. */
public final class Context implements AutoCloseable {
    private final NativeBridge bridge;
    private final Map<String, String> restoredState;
    private final java.util.List<Runnable> cleanups = new java.util.ArrayList<>();
    private ScreenComponent screen;
    private BridgeRuntime runtime;
    private boolean closed;
    private java.util.function.Consumer<MegalodonteApp.Event> events = event -> {};
    void setEventHandler(java.util.function.Consumer<MegalodonteApp.Event> handler) { events = Objects.requireNonNull(handler); }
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
        RouterBuilder(megalodonte.base.route.RouterBase router) { this.router = router; }
        public void start() { router.start(); }
    }

    /**
     * Handles the system Back action: the router returns to the previous
     * route. Called by the platform host.
     * @return false when there is nothing to go back to, so the host applies
     *         the platform default
     */
    public boolean handleBack() { return router != null && router.back(); }

    /** Router hook: tells the host whether Back has a destination. */
    public void backAvailabilityChanged(boolean available) {
        backAvailable = available;
        backListener.accept(available);
    }

    /** Host hook: notified whenever Back starts or stops having a destination. */
    public void onBackAvailabilityChanged(java.util.function.Consumer<Boolean> listener) {
        backListener = Objects.requireNonNull(listener);
        listener.accept(backAvailable);
    }

    /** Registers cleanup to run when this context closes.
     * @param cleanup cleanup action
     */
    public void onClose(Runnable cleanup) { cleanups.add(Objects.requireNonNull(cleanup)); }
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
     * @param screen screen component to render in place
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
     * @param next screen to show
     * @param keepCurrent keep the current screen alive instead of destroying it
     * @param firstShow whether {@code next} was never shown before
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

    /** Re-renders whatever screen is mounted (for example after a theme change); no-op before the first screen. */
    public void refreshView() {
        if (screen != null) updateView(screen);
    }
    public Map<String, String> saveState() { return screen == null ? Map.of() : Map.copyOf(screen.saveState()); }
    public void useView(Class<? extends ScreenComponent> screen) {
        try { useView(screen.getDeclaredConstructor().newInstance()); }
        catch (ReflectiveOperationException error) { throw new IllegalArgumentException("Cannot instantiate screen: " + screen.getName(), error); }
    }
    boolean hasView() { return runtime != null; }
    public megalodonte.contracts.BackendContract backendContract() { return bridge.contract(); }
    @Override public void close() {
        close(true);
    }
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
