package megalodonte.base.route;

import java.util.Objects;

/**
 * Route metadata on Android. Mirrors the desktop {@code RouteProps} without
 * the window-only values (width, height, resizable, icon, full screen), which
 * do not exist on a phone screen.
 *
 * @param name screen title
 */
public record RouteProps(String name) {
    /** Rejects a {@code null} name. */
    public RouteProps {
        Objects.requireNonNull(name, "name");
    }
}
