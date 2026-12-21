package megalodonte.base.route.v2;

/**
 * Context handed to each routed screen on Android, in the same package and
 * with the same navigation methods as the desktop {@code ScreenContextInterface}.
 * Window-only members (Stage, Scene, spawnWindow, full screen) do not exist
 * here; {@link #back()} is Android-specific.
 */
public interface ScreenContextInterface extends megalodonte.contracts.ScreenContextContract {
    /** Returns to the previous route; false when there is none.
     * The calling screen is destroyed; the previous one comes back with its state.
     * @return {@code true} when a previous route was shown
     */
    boolean back();

    /**
     * Returns to the most recent {@code path} on the back stack, which comes
     * back with its state; false when it is not on the stack.
     * Screens above it, including the current one, are destroyed.
     * @param path navigated path, compared as an exact string
     * @return {@code true} when the path is current or was found on the stack
     */
    boolean backTo(String path);

    /**
     * Tells whether {@link #back()} would show a previous route, e.g. to show
     * or hide a back button in the screen.
     *
     * @return {@code true} when the back stack is not empty
     */
    boolean canGoBack();

    /** Identification of the route as navigated, e.g. {@code "DETAILS/42"}.
     * @return the path this screen was created for
     */
    String currentPath();
}
