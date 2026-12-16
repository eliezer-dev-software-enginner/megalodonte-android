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
 * <p>A single window shows one route at a time; navigating keeps a back
 * stack that the system Back button walks. Each visit builds a new screen.
 * The stack is not kept across Activity recreation.</p>
 */
public final class Router implements RouterBase {
    private final RouteTable table;
    private final Deque<String> history = new ArrayDeque<>();
    private Context context;
    private String currentPath;

    public Router(RouteTable table) { this.table = Objects.requireNonNull(table, "table"); }

    @Override public void bind(Context context) { this.context = Objects.requireNonNull(context, "context"); }

    @Override public void start() {
        history.clear();
        show(table.entrypoint());
    }

    /** Shows {@code path}, pushing the current route onto the back stack. */
    public void navigate(String path) {
        Objects.requireNonNull(path, "path");
        if (path.equals(currentPath)) return;
        table.resolve(path);
        if (currentPath != null) history.push(currentPath);
        show(path);
    }

    /** Shows {@code path} and clears the back stack. */
    public void navigateAndCloseOthers(String path) {
        Objects.requireNonNull(path, "path");
        table.resolve(path);
        history.clear();
        if (!path.equals(currentPath)) show(path);
        else notifyBackAvailability();
    }

    @Override public boolean back() {
        if (history.isEmpty()) return false;
        show(history.pop());
        return true;
    }

    @Override public boolean canGoBack() { return !history.isEmpty(); }

    public String currentPath() { return currentPath; }

    private void show(String path) {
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
        context.useView(screen);
        currentPath = path;
        notifyBackAvailability();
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
        @Override public boolean canGoBack() { return Router.this.canGoBack(); }
        @Override public String currentPath() { return path; }
    }
}
