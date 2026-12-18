package megalodonte.application;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import megalodonte.base.components.ScreenComponent;

/**
 * Named screen routes backed by the Android Megalodonte context.
 * <p>
 * Every navigation builds a new screen from its supplier and shows it with
 * {@link Context#useView(ScreenComponent)}, so the previous screen is always
 * destroyed: going back recreates the earlier screen instead of restoring it.
 * The system Back button is not connected to this router.
 * </p>
 * @deprecated use {@code megalodonte.router.v5.Router} with a
 * {@code RouteTable} and {@code context.useRouter(router).start()}, the same
 * API as desktop, with route params and the system Back button wired in.
 */
@Deprecated
public final class AndroidRouter {
    private final Context context;
    private final Map<String, Supplier<? extends ScreenComponent>> routes = new HashMap<>();
    private final Deque<String> history = new ArrayDeque<>();
    private String currentPath;

    /**
     * Creates an empty router that shows its screens in {@code context}.
     *
     * @param context application context that mounts the screens
     */
    public AndroidRouter(Context context) { this.context = Objects.requireNonNull(context); }

    /**
     * Registers a route.
     *
     * @param path   exact path starting with {@code /}, such as {@code "/settings"};
     *               no parameters are supported
     * @param screen builds a new screen every time the route is shown
     * @return this router, for chaining
     * @throws IllegalArgumentException when the path does not start with
     *                                  {@code /} or is already registered
     */
    public AndroidRouter route(String path, Supplier<? extends ScreenComponent> screen) {
        if (path == null || !path.startsWith("/") || path.isBlank())
            throw new IllegalArgumentException("Route paths must start with /");
        if (routes.putIfAbsent(path, Objects.requireNonNull(screen)) != null)
            throw new IllegalArgumentException("Duplicate route: " + path);
        return this;
    }

    /**
     * Clears the history and shows {@code path} as the first screen.
     *
     * @param path registered path
     * @throws IllegalArgumentException when the path is not registered
     */
    public void start(String path) {
        history.clear();
        show(path);
    }

    /**
     * Shows {@code path} and pushes the current path on the history. Does
     * nothing when {@code path} is already the current route.
     *
     * @param path registered path
     * @throws IllegalArgumentException when the path is not registered
     */
    public void navigate(String path) {
        requireRoute(path);
        if (path.equals(currentPath)) return;
        if (currentPath != null) history.push(currentPath);
        show(path);
    }

    /**
     * Shows the previous path, rebuilding its screen from the supplier.
     *
     * @return {@code false} when the history is empty
     */
    public boolean back() {
        if (history.isEmpty()) return false;
        show(history.pop());
        return true;
    }

    /**
     * Returns the path of the visible screen.
     *
     * @return the current path, or {@code null} before {@link #start(String)}
     */
    public String currentPath() { return currentPath; }

    /** Rebuild the current screen while preserving the back stack.
     * <p>A new screen instance is created, so its fields start over; the old
     * one receives {@code onDestroy}. Does nothing before the first screen.</p>
     */
    public void refresh() {
        if (currentPath != null) show(currentPath);
    }

    /**
     * Builds the screen for {@code path}, mounts it and records it as current.
     *
     * @param path registered path
     * @throws IllegalArgumentException when the path is not registered
     * @throws IllegalStateException    when the supplier returns {@code null}
     */
    private void show(String path) {
        ScreenComponent screen = requireRoute(path).get();
        if (screen == null) throw new IllegalStateException("Route returned no screen: " + path);
        context.useView(screen);
        currentPath = path;
    }

    /**
     * Looks up the supplier registered for {@code path}.
     *
     * @param path path to look up
     * @return the registered supplier
     * @throws IllegalArgumentException when the path is not registered
     */
    private Supplier<? extends ScreenComponent> requireRoute(String path) {
        Supplier<? extends ScreenComponent> screen = routes.get(path);
        if (screen == null) throw new IllegalArgumentException("Unknown route: " + path);
        return screen;
    }
}
