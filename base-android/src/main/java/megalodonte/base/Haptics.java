package megalodonte.base;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Short vibrations that answer a touch. Call from the UI thread.
 *
 * <pre>{@code
 * Haptics.onTaps(true);                       // once, in main(): every button vibrates
 * Haptics.perform(Haptics.Type.LONG_PRESS);   // a single vibration, whenever needed
 * }</pre>
 *
 * <p>Nothing vibrates when the user turned touch vibration off in the system
 * settings or the device cannot vibrate. Android decides the strength, except
 * in {@link Type#LONG_PRESS} and {@link Type#REJECT}. The library declares the {@code VIBRATE}
 * permission, which is granted at install without asking the user.</p>
 */
public final class Haptics {
    /** Meaning of a vibration; the device chooses the matching pattern. */
    public enum Type {
        /** Brief answer to a tap. */
        TAP,
        /** Answer to a long press, longer and stronger than a tap. */
        LONG_PRESS,
        /** An action succeeded. */
        CONFIRM,
        /** An action failed or was refused: two quick vibrations in a row. */
        REJECT
    }

    private static boolean onTaps;
    private static Consumer<Type> device;

    private Haptics() { }

    /**
     * Turns on or off a brief vibration in every tap on a button: {@code Button},
     * {@code Clickable}, layouts with {@code onClick}, {@code Checkbox},
     * {@code Switch}, menu items and the password eye. Off by default. The system
     * Back button is not included, because Android already gives it its own.
     *
     * @param enabled whether taps vibrate
     */
    public static void onTaps(boolean enabled) { onTaps = enabled; }

    /**
     * Vibrates once, whether or not {@link #onTaps} is on.
     *
     * @param type meaning of the vibration
     */
    public static void perform(Type type) {
        Objects.requireNonNull(type, "type");
        if (device != null) device.accept(type);
    }

    /** Called by the renderer in each tap, before the action; vibrates only when {@link #onTaps} is on. */
    public static void tap() { if (onTaps) perform(Type.TAP); }

    /**
     * Called by the host Activity to say how to vibrate.
     *
     * @param performer vibrates the device
     */
    public static void attach(Consumer<Type> performer) { device = Objects.requireNonNull(performer); }

    /**
     * Called by the host Activity when it ends. Does nothing if another host has
     * already taken its place, as when an Activity is recreated.
     *
     * @param performer the one given to {@link #attach}
     */
    public static void detach(Consumer<Type> performer) { if (device == performer) device = null; }
}
