package megalodonte.base.route;

import java.util.Objects;

/**
 * A route: identification (with optional {@code ${name}} segments), the
 * factory that builds its screen, and its props. Same shape as the desktop
 * {@code Route}.
 */
public record Route(String identification, ScreenFactory factory, RouteProps props) {
    public Route {
        Objects.requireNonNull(identification, "identification");
        Objects.requireNonNull(factory, "factory");
        Objects.requireNonNull(props, "props");
        if (identification.isBlank()) throw new IllegalArgumentException("Route identification must not be blank");
    }

    /** Route whose title is its identification. */
    public Route(String identification, ScreenFactory factory) {
        this(identification, factory, new RouteProps(identification));
    }
}
