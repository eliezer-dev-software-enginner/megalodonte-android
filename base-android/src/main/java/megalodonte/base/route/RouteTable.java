package megalodonte.base.route;

import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Route definitions plus the entrypoint, matched with the shared
 * {@link megalodonte.contracts.RouteMatcher} exactly as on desktop.
 */
public final class RouteTable {
    public record ResolvedRoute(Route route, Map<String, String> params) { }

    private final Set<Route> routes;
    private final String entrypoint;
    private final megalodonte.contracts.RouteMatcher<Route> matcher;

    public RouteTable(Set<Route> routes, String entrypoint) {
        this.routes = Set.copyOf(routes);
        this.entrypoint = Objects.requireNonNull(entrypoint, "entrypoint");
        this.matcher = new megalodonte.contracts.RouteMatcher<>(this.routes, Route::identification);
        long distinct = this.routes.stream().map(Route::identification).distinct().count();
        if (distinct != this.routes.size()) throw new IllegalArgumentException("Duplicate route identification");
    }

    public String entrypoint() { return entrypoint; }

    public Set<Route> routes() { return routes; }

    /** @throws RouteNotFoundException when no route matches */
    public ResolvedRoute resolve(String path) {
        return matcher.resolve(Objects.requireNonNull(path, "path"))
            .map(match -> new ResolvedRoute(match.route(), match.params()))
            .orElseThrow(() -> new RouteNotFoundException(path));
    }
}
