package megalodonte.base.route;

import megalodonte.base.components.ScreenComponent;
import megalodonte.base.route.v2.ScreenContextInterface;

/** Builds a route's screen; receives the screen context, as on desktop. */
@FunctionalInterface
public interface ScreenFactory {
    ScreenComponent create(ScreenContextInterface ctx) throws Exception;
}
