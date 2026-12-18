package megalodonte.base.route;

/** No registered route matches the requested identification (same as desktop). */
public class RouteNotFoundException extends RuntimeException {
    /**
     * Creates the exception with a message naming the requested path.
     *
     * @param identification path that matched no route
     */
    public RouteNotFoundException(String identification) {
        super("Route not found: " + identification);
    }
}
