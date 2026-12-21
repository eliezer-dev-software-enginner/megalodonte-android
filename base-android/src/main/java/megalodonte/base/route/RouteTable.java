package megalodonte.base.route;

import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Route definitions plus the entrypoint, matched with the shared
 * {@link megalodonte.contracts.RouteMatcher} exactly as on desktop.
 */
public final class RouteTable {
    /**
     * Result of {@link #resolve(String)}.
     *
     * @param route  the matched route
     * @param params values of the route's {@code ${name}} segments taken from
     *               the requested path; empty when the route has none
     */
    public record ResolvedRoute(Route route, Map<String, String> params) { }

    private final Set<Route> routes;
    private final String entrypoint;
    private final megalodonte.contracts.RouteMatcher<Route> matcher;

    /**
     * Builds an immutable table.
     *
     * @param routes     route definitions; copied, must not contain {@code null}
     * @param entrypoint path shown by {@code Router.start()}; it is resolved
     *                   only when the router starts, not validated here
     * @throws IllegalArgumentException when two routes share the same identification
     */
    public RouteTable(Set<Route> routes, String entrypoint) {
        this.routes = Set.copyOf(routes);
        this.entrypoint = Objects.requireNonNull(entrypoint, "entrypoint");
        this.matcher = new megalodonte.contracts.RouteMatcher<>(this.routes, Route::identification);
        long distinct = this.routes.stream().map(Route::identification).distinct().count();
        if (distinct != this.routes.size()) throw new IllegalArgumentException("Duplicate route identification");
    }

    /**
     * Returns the path of the first screen.
     *
     * @return the entrypoint path given to the constructor
     */
    public String entrypoint() { return entrypoint; }

    /**
     * Returns every registered route.
     *
     * @return immutable set of routes
     */
    public Set<Route> routes() { return routes; }

    /**
     * Finds the route for a navigated path, segment by segment.
     * <p>Only routes with the same number of {@code /}-separated segments
     * match; a {@code ${name}} segment accepts any non-empty value. When
     * several routes match, the one with more literal segments wins, e.g.
     * {@code "DETAILS/new"} beats {@code "DETAILS/${id}"} for
     * {@code "DETAILS/new"}.</p>
     *
     * @param path navigated path, e.g. {@code "DETAILS/42"}
     * @return the matched route with its parameter values
     * @throws RouteNotFoundException when no route matches
     * @throws IllegalArgumentException when the best matches are tied
     *                                  (ambiguous route table)
     */
    public ResolvedRoute resolve(String path) {
        return matcher.resolve(Objects.requireNonNull(path, "path"))
            .map(match -> new ResolvedRoute(match.route(), match.params()))
            .orElseThrow(() -> new RouteNotFoundException(path));
    }
}
