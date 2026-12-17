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
    private record Entry(String path, ScreenComponent screen) { }

    private final RouteTable table;
    private final Deque<Entry> history = new ArrayDeque<>();
    private Context context;
    private Entry current;

    public Router(RouteTable table) { this.table = Objects.requireNonNull(table, "table"); }

    @Override public void bind(Context context) {
        this.context = Objects.requireNonNull(context, "context");
        context.onClose(this::destroyHistory);
    }

    @Override public void start() {
        Entry next = create(table.entrypoint());
        destroyHistory();
        show(next, false, true);
    }

    /** Shows {@code path} and keeps the current screen alive on the back stack. */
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

    /** Shows {@code path} and destroys every other screen, clearing the back stack. */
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

    @Override public boolean back() {
        if (history.isEmpty()) return false;
        show(history.pop(), false, false);
        return true;
    }

    /**
     * Returns to the most recent {@code path} on the back stack, destroying the
     * screens above it; that screen comes back with its state.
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

    @Override public boolean canGoBack() { return !history.isEmpty(); }

    public String currentPath() { return current == null ? null : current.path(); }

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

    private void show(Entry next, boolean keepCurrent, boolean firstShow) {
        context.showView(next.screen(), keepCurrent, firstShow);
        current = next;
        notifyBackAvailability();
    }

    private void destroyHistory() {
        while (!history.isEmpty()) history.pop().screen().onDestroy();
    }

    private void notifyBackAvailability() {
        if (context != null) context.backAvailabilityChanged(canGoBack());
    }

    private final class RoutedScreenContext implements ScreenContextInterface {
        private final String path;
        private final Map<String, String> params;

        RoutedScreenContext(String path, Map<String, String> params) {
            this.path = path;
            this.params = Map.copyOf(params);
        }

        @Override public void navigate(String target) { Router.this.navigate(target); }
        @Override public void navigateAndCloseOthers(String target) { Router.this.navigateAndCloseOthers(target); }
        @Override public Map<String, String> getParams() { return params; }
        @Override public boolean back() { return Router.this.back(); }
        @Override public boolean backTo(String target) { return Router.this.backTo(target); }
        @Override public boolean canGoBack() { return Router.this.canGoBack(); }
        @Override public String currentPath() { return path; }
    }
}
