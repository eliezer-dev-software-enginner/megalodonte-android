package megalodonte.base.route;

/** No registered route matches the requested identification (same as desktop). */
public class RouteNotFoundException extends RuntimeException {
    public RouteNotFoundException(String identification) {
        super("Route not found: " + identification);
    }
}
