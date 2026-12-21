package megalodonte.router.v5;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.Objects;
import megalodonte.application.Context;
import megalodonte.base.components.ScreenComponent;
import megalodonte.base.route.RouteTable;
import megalodonte.base.route.RouterBase;
import megalodonte.base.route.v2.ScreenContextInterface;

/**
 * Android router with the desktop API: routes in a {@link RouteTable}, screens
 * built by {@code ScreenFactory} from a {@link ScreenContextInterface}, and
 * {@code context.useRouter(router).start()} to begin.
 *
 * <pre>{@code
 * var table = new RouteTable(Set.of(
 *     new Route("HOME", HomeScreen::new, new RouteProps("Início")),
 *     new Route("DETAILS/${id}", DetailsScreen::new, new RouteProps("Detalhes"))
 * ), "HOME");
 * context.useRouter(new Router(table)).start();
 *
 * // inside a screen
 * ctx.navigate("DETAILS/42");          // keeps the way back
 * ctx.getParams().get("id");           // "42"
 * ctx.navigateAndCloseOthers("HOME");  // clears the back stack
 * }</pre>
 *
 * <p>A single window shows one route at a time. {@code navigate} keeps the
 * current screen <em>alive</em> on the back stack ({@code onHide}): Back shows
 * that same instance again ({@code onShow}), with its fields and states. A
 * screen is destroyed only when it leaves the stack. The stack is not kept
 * across Activity recreation.</p>
 */
public final class Router implements RouterBase {
    /**
     * One shown route: the path as navigated (with parameter values filled in)
     * and the screen instance built for it.
     *
     * @param path   navigated path, e.g. {@code "DETAILS/42"}
     * @param screen screen instance; kept alive while the entry is on the stack
     */
    private record Entry(String path, ScreenComponent screen) { }

    private final RouteTable table;
    private final Deque<Entry> history = new ArrayDeque<>();
    private Context context;
    private Entry current;

    /**
     * Creates a router over {@code table}. It shows nothing until it is bound
     * with {@code context.useRouter(router)} and started.
     *
     * @param table routes and entrypoint
     */
    public Router(RouteTable table) { this.table = Objects.requireNonNull(table, "table"); }

    /**
     * Attaches the router to {@code context} and registers a close hook that
     * destroys the screens left on the back stack when the Activity is
     * destroyed (the visible screen is destroyed by the context itself).
     *
     * @param context context that shows the screens
     */
    @Override public void bind(Context context) {
        this.context = Objects.requireNonNull(context, "context");
        context.onClose(this::destroyHistory);
    }

    /**
     * Shows the entrypoint as a new screen with an empty back stack. Screens
     * on the stack receive {@code onDestroy}; the visible one, if any, is
     * destroyed by the screen change.
     *
     * @throws IllegalStateException     when the router is not bound, or the
     *                                   screen factory fails or returns {@code null}
     * @throws megalodonte.base.route.RouteNotFoundException when the entrypoint
     *                                   matches no route
     */
    @Override public void start() {
        Entry next = create(table.entrypoint());
        destroyHistory();
        show(next, false, true);
    }

    /** Shows {@code path} and keeps the current screen alive on the back stack.
     * <p>The target always gets a new screen instance ({@code onMount}), even
     * when the same path is already further down the stack. Navigating to the
     * current path (same string) does nothing. If showing the new screen
     * fails, the previous entry is removed from the stack again before the
     * error propagates.</p>
     * @param path route identification with parameter values, e.g. {@code "DETAILS/42"}
     * @throws megalodonte.base.route.RouteNotFoundException when no route matches
     * @throws IllegalStateException when the router is not bound, or the
     *                               screen factory fails or returns {@code null}
     */
    public void navigate(String path) {
        Objects.requireNonNull(path, "path");
        if (current != null && path.equals(current.path())) return;
        Entry next = create(path);
        Entry previous = current;
        if (previous != null) history.push(previous);
        try {
            show(next, true, true);
        } catch (RuntimeException error) {
            if (previous != null) history.pop();
            throw error;
        }
    }

    /** Shows {@code path} and destroys every other screen, clearing the back stack.
     * <p>When {@code path} is already the current route, the current screen is
     * kept as is (not re-rendered) and only the stack is cleared.</p>
     * @param path route identification with parameter values
     * @throws megalodonte.base.route.RouteNotFoundException when no route matches
     * @throws IllegalStateException when the router is not bound, or the
     *                               screen factory fails or returns {@code null}
     */
    public void navigateAndCloseOthers(String path) {
        Objects.requireNonNull(path, "path");
        if (current != null && path.equals(current.path())) {
            destroyHistory();
            notifyBackAvailability();
            return;
        }
        Entry next = create(path);
        destroyHistory();
        show(next, false, true);
    }

    /**
     * Pops the back stack: the current screen receives {@code onDestroy} and
     * the previous instance is rendered again and receives {@code onShow}.
     *
     * @return {@code false} when the stack is empty, so the caller (e.g. the
     *         system Back handler) can apply its default behavior
     */
    @Override public boolean back() {
        if (history.isEmpty()) return false;
        show(history.pop(), false, false);
        return true;
    }

    /**
     * Returns to the most recent {@code path} on the back stack, destroying the
     * screens above it; that screen comes back with its state.
     * <p>The current screen is destroyed as well; the found screen receives
     * {@code onShow}. Paths are compared as exact strings, so
     * {@code "DETAILS/42"} does not match {@code "DETAILS/43"}.</p>
     * @param path navigated path to return to
     * @return true when {@code path} is the current route or was found on the stack
     */
    public boolean backTo(String path) {
        Objects.requireNonNull(path, "path");
        if (current != null && path.equals(current.path())) return true;
        if (history.stream().noneMatch(entry -> entry.path().equals(path))) return false;
        while (!history.peek().path().equals(path)) history.pop().screen().onDestroy();
        show(history.pop(), false, false);
        return true;
    }

    /**
     * Tells whether {@link #back()} has a destination.
     *
     * @return {@code true} when the back stack is not empty
     */
    @Override public boolean canGoBack() { return !history.isEmpty(); }

    /**
     * Returns the path of the visible route.
     *
     * @return the navigated path, or {@code null} before {@link #start()}
     */
    public String currentPath() { return current == null ? null : current.path(); }

    /**
     * Resolves {@code path} and builds a new screen for it with a
     * {@code ScreenContextInterface} carrying the route parameters. Nothing is
     * shown yet, so a failure leaves the current screen and stack untouched.
     *
     * @param path navigated path
     * @return a new entry for the path
     * @throws IllegalStateException when the router is not bound, the factory
     *                               throws a checked exception (wrapped), or it
     *                               returns {@code null}
     * @throws megalodonte.base.route.RouteNotFoundException when no route matches
     */
    private Entry create(String path) {
        if (context == null) throw new IllegalStateException("Router must be bound with context.useRouter(router)");
        RouteTable.ResolvedRoute resolved = table.resolve(path);
        ScreenComponent screen;
        try {
            screen = resolved.route().factory().create(new RoutedScreenContext(path, resolved.params()));
        } catch (RuntimeException error) {
            throw error;
        } catch (Exception error) {
            throw new IllegalStateException("Could not create the screen for route " + path, error);
        }
        if (screen == null) throw new IllegalStateException("Route returned no screen: " + path);
        return new Entry(path, screen);
    }

    /**
     * Shows {@code next} through {@link Context#showView}, records it as
     * current and notifies the host whether Back is available.
     *
     * @param next        entry to show
     * @param keepCurrent hide ({@code onHide}) instead of destroying the current screen
     * @param firstShow   {@code true} for a new screen ({@code onMount}),
     *                    {@code false} for one coming back from the stack ({@code onShow})
     */
    private void show(Entry next, boolean keepCurrent, boolean firstShow) {
        context.showView(next.screen(), keepCurrent, firstShow);
        current = next;
        notifyBackAvailability();
    }

    /** Empties the back stack, calling {@code onDestroy} on each kept screen, most recent first. */
    private void destroyHistory() {
        while (!history.isEmpty()) history.pop().screen().onDestroy();
    }

    /** Reports {@link #canGoBack()} to the context so the host can enable or disable its Back handling. */
    private void notifyBackAvailability() {
        if (context != null) context.backAvailabilityChanged(canGoBack());
    }

    /**
     * Context handed to each screen factory. Navigation methods delegate to
     * the router; parameters and path are fixed to the route the screen was
     * created for.
     */
    private final class RoutedScreenContext implements ScreenContextInterface {
        private final String path;
        private final Map<String, String> params;

        /**
         * Captures the route data of the screen being created.
         *
         * @param path   navigated path of the screen being created
         * @param params values of the route's {@code ${name}} segments; copied
         */
        RoutedScreenContext(String path, Map<String, String> params) {
            this.path = path;
            this.params = Map.copyOf(params);
        }

        /**
         * Delegates to {@link Router#navigate(String)}.
         *
         * @param target path to show; the calling screen stays on the back stack
         */
        @Override public void navigate(String target) { Router.this.navigate(target); }
        /**
         * Delegates to {@link Router#navigateAndCloseOthers(String)}.
         *
         * @param target path to show after clearing the back stack
         */
        @Override public void navigateAndCloseOthers(String target) { Router.this.navigateAndCloseOthers(target); }
        /**
         * Returns the parameter values of the route this screen was built for.
         *
         * @return immutable map from segment name to value, e.g.
         *         {@code id -> "42"} for {@code "DETAILS/${id}"}; empty when the
         *         route has no parameters
         */
        @Override public Map<String, String> getParams() { return params; }
        /**
         * Delegates to {@link Router#back()}.
         *
         * @return {@code false} when there is no previous route
         */
        @Override public boolean back() { return Router.this.back(); }
        /**
         * Delegates to {@link Router#backTo(String)}.
         *
         * @param target navigated path to return to
         * @return {@code false} when it is neither current nor on the stack
         */
        @Override public boolean backTo(String target) { return Router.this.backTo(target); }
        /**
         * Delegates to {@link Router#canGoBack()}.
         *
         * @return {@code true} when the back stack is not empty
         */
        @Override public boolean canGoBack() { return Router.this.canGoBack(); }
        /**
         * Returns the path this screen was created for, which is not
         * necessarily the router's current path (e.g. for a hidden screen).
         *
         * @return navigated path of this screen
         */
        @Override public String currentPath() { return path; }
    }
}
