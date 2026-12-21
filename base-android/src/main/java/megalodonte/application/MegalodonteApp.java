package megalodonte.application;

import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import megalodonte.android.core.NativeBridge;

/**
 * Client entry point shared with the desktop framework.
 * <p>
 * On Android the Activity owns the process lifecycle, so the flow is inverted
 * compared with desktop: the framework Activity calls {@link #launch}, which
 * runs the app's {@code main}; {@code main} calls one of the {@code run}
 * overloads, which hands the freshly created {@link Context} to the
 * configuration callback. Each Activity instance (including one recreated
 * after a rotation) gets its own context.
 * </p>
 */
public final class MegalodonteApp {
    /**
     * Application events delivered to the listener given to {@code run}.
     * {@code CloseRequest}: the Activity is finishing (not just being
     * recreated) and the context has been closed.
     */
    public enum Event { CloseRequest }
    // Holds the context only while launch() runs main() on the UI thread, so
    // run() can find it without the client passing it around; cleared in finally.
    private static final ThreadLocal<Context> launching = new ThreadLocal<>();
    private static volatile String applicationName = "Megalodonte App";
    private static volatile String applicationIcon;

    /** Static entry point only; not instantiable. */
    private MegalodonteApp() { }

    /**
     * Records the application name, for API parity with desktop. The Android
     * host takes the visible name from the manifest, not from this value.
     *
     * @param name application name
     */
    public static void appName(String name) { applicationName = Objects.requireNonNull(name); }

    /**
     * Records the application icon path, for API parity with desktop. The
     * Android launcher icon comes from the manifest, not from this value.
     *
     * @param classpathResourcePath classpath path of the icon resource
     */
    public static void appIcon(String classpathResourcePath) { applicationIcon = Objects.requireNonNull(classpathResourcePath); }

    /**
     * Returns the name recorded by {@link #appName(String)}.
     *
     * @return the application name; {@code "Megalodonte App"} by default
     */
    public static String appName() { return applicationName; }

    /**
     * Returns the icon path recorded by {@link #appIcon(String)}.
     *
     * @return the icon resource path, or {@code null} when none was set
     */
    public static String appIcon() { return applicationIcon; }

    /** Same client entry point as the desktop framework.
     * <p>Must be called synchronously from the {@code main} that
     * {@link #launch} is running, on the same thread; the callback must show a
     * screen ({@code context.useView} or {@code context.useRouter(...).start()}).</p>
     * @param configure receives the application context
     * @throws IllegalStateException when called outside {@link #launch}
     */
    public static void run(Consumer<Context> configure) {
        Context context = launching.get();
        if (context == null) throw new IllegalStateException("MegalodonteApp.run requires a platform host");
        Objects.requireNonNull(configure).accept(context);
    }

    /**
     * Like {@link #run(Consumer)}, also registering a listener for application
     * events before {@code configure} runs.
     *
     * @param configure receives the application context
     * @param events    receives {@link Event}s such as {@link Event#CloseRequest}
     * @throws IllegalStateException when called outside {@link #launch}
     */
    public static void run(Consumer<Context> configure, Consumer<Event> events) {
        run(context -> { context.setEventHandler(events); configure.accept(context); });
    }

    /**
     * Desktop-compatible overload. {@code hostClass} and {@code args} are only
     * checked for null: on Android the Activity is the host.
     *
     * @param hostClass desktop host class, unused on Android
     * @param args      command-line arguments, unused on Android
     * @param configure receives the application context
     * @throws IllegalStateException when called outside {@link #launch}
     */
    public static void run(Class<? extends MegalodonteApplication> hostClass, String[] args,
                           Consumer<Context> configure) {
        Objects.requireNonNull(hostClass);
        Objects.requireNonNull(args);
        run(configure);
    }

    /**
     * Desktop-compatible overload with an event listener; see
     * {@link #run(Consumer, Consumer)}.
     *
     * @param hostClass desktop host class, unused on Android
     * @param args      command-line arguments, unused on Android
     * @param configure receives the application context
     * @param events    receives {@link Event}s
     * @throws IllegalStateException when called outside {@link #launch}
     */
    public static void run(Class<? extends MegalodonteApplication> hostClass, String[] args,
                           Consumer<Context> configure, Consumer<Event> events) {
        Objects.requireNonNull(hostClass);
        Objects.requireNonNull(args);
        run(configure, events);
    }

    /** Platform bootstrap; Android's framework Activity supplies the bridge.
     * <p>Called from {@code Activity.onCreate} on the UI thread. It creates a
     * {@link Context}, makes it visible to {@code run} for the duration of
     * {@code main}, and requires {@code main} to have mounted a screen. On
     * failure the context is closed without emitting {@code CloseRequest}.</p>
     * @param bridge        native bridge bound to the Activity's root view
     * @param restoredState values from the Activity's saved Bundle; empty on a
     *                      fresh launch
     * @param main          the app's entry code, which must call {@code run}
     * @return the live context; the host must close it in {@code onDestroy}
     * @throws IllegalStateException when called again while a launch is in
     *                               progress on this thread, or when
     *                               {@code main} did not show a screen
     */
    public static Context launch(NativeBridge bridge, Map<String, String> restoredState, Runnable main) {
        if (launching.get() != null) throw new IllegalStateException("Nested application launch");
        Context context = new Context(bridge, restoredState);
        launching.set(context);
        try {
            Objects.requireNonNull(main).run();
            if (!context.hasView()) throw new IllegalStateException("Main must select a screen with context.useView");
            return context;
        } catch (RuntimeException error) {
            context.close(false);
            throw error;
        } finally {
            launching.remove();
        }
    }
}
