package megalodonte.base.route;

import megalodonte.application.Context;

/** Router bound to the Android {@link Context}; see {@code megalodonte.router.v5.Router}. */
public interface RouterBase {
    /** Called by {@link Context#useRouter(RouterBase)}. */
    void bind(Context context);

    /** Shows the entrypoint route with an empty back stack. */
    void start();

    /** Returns to the previous route; false when already at the first one. */
    boolean back();

    boolean canGoBack();
}
