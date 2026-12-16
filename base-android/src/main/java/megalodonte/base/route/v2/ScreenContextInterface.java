package megalodonte.base.route.v2;

/**
 * Context handed to each routed screen on Android, in the same package and
 * with the same navigation methods as the desktop {@code ScreenContextInterface}.
 * Window-only members (Stage, Scene, spawnWindow, full screen) do not exist
 * here; {@link #back()} is Android-specific.
 */
public interface ScreenContextInterface extends megalodonte.contracts.ScreenContextContract {
    /** Returns to the previous route; false when there is none. */
    boolean back();

    /**
     * Returns to the most recent {@code path} on the back stack, which comes
     * back with its state; false when it is not on the stack.
     */
    boolean backTo(String path);

    boolean canGoBack();

    /** Identification of the route as navigated, e.g. {@code "DETAILS/42"}. */
    String currentPath();
}
