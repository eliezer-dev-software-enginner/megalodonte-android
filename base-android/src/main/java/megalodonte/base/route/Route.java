package megalodonte.base.route;

import java.util.Objects;

/**
 * A route: identification (with optional {@code ${name}} segments), the
 * factory that builds its screen, and its props. Same shape as the desktop
 * {@code Route}.
 *
 * @param identification route path such as {@code "DETAILS/${id}"}; each
 *                       {@code ${name}} segment captures a parameter
 * @param factory        builds a new screen on each navigation to the route
 * @param props          route metadata such as the screen title
 */
public record Route(String identification, ScreenFactory factory, RouteProps props) {
    /**
     * Validates the components.
     *
     * @throws IllegalArgumentException when {@code identification} is blank
     */
    public Route {
        Objects.requireNonNull(identification, "identification");
        Objects.requireNonNull(factory, "factory");
        Objects.requireNonNull(props, "props");
        if (identification.isBlank()) throw new IllegalArgumentException("Route identification must not be blank");
    }

    /** Route whose title is its identification.
     * @param identification route path, optionally with {@code ${name}} segments
     * @param factory        builds the screen each time the route is navigated to
     */
    public Route(String identification, ScreenFactory factory) {
        this(identification, factory, new RouteProps(identification));
    }
}
