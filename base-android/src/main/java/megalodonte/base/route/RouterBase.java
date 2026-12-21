package megalodonte.base.route;

import megalodonte.application.Context;

/** Router bound to the Android {@link Context}; see {@code megalodonte.router.v5.Router}. */
public interface RouterBase {
    /** Called by {@link Context#useRouter(RouterBase)}.
     * @param context context the router will show its screens in
     */
    void bind(Context context);

    /** Shows the entrypoint route with an empty back stack. */
    void start();

    /** Returns to the previous route; false when already at the first one.
     * Called by the context when the user presses the system Back button.
     * @return {@code true} when a previous route was shown
     */
    boolean back();

    /**
     * Tells whether {@link #back()} would show a previous route.
     *
     * @return {@code true} when the back stack is not empty
     */
    boolean canGoBack();
}
