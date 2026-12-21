package megalodonte.base.route;

import megalodonte.base.components.ScreenComponent;
import megalodonte.base.route.v2.ScreenContextInterface;

/** Builds a route's screen; receives the screen context, as on desktop. */
@FunctionalInterface
public interface ScreenFactory {
    /**
     * Creates a new screen instance; called on every navigation to the route
     * (going back reuses the kept instance instead). Typically a constructor
     * reference such as {@code DetailsScreen::new}.
     *
     * @param ctx navigation and route parameters for the new screen
     * @return the screen; must not be {@code null}
     * @throws Exception any failure; the router wraps checked exceptions in an
     *                   {@link IllegalStateException}
     */
    ScreenComponent create(ScreenContextInterface ctx) throws Exception;
}
