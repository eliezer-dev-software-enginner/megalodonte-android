package megalodonte.android.bridge;

import android.graphics.Color;

/**
 * Parses Megalodonte color strings with the same rules as the desktop (CSS):
 * {@code transparent}, named colors, {@code #RGB}, {@code #RGBA},
 * {@code #RRGGBB} and {@code #RRGGBBAA}. Android's own
 * {@link Color#parseColor(String)} rejects the short forms and reads eight
 * digits as {@code #AARRGGBB}, so both are converted first.
 */
final class AndroidColors {
    /** Static helper; not instantiable. */
    private AndroidColors() { }

    /**
     * Converts a Megalodonte color string to an Android ARGB int. Short hex forms are expanded by
     * doubling each digit ({@code #0F8} becomes {@code #00FF88}); an eight-digit value is read as
     * CSS {@code #RRGGBBAA} and reordered to Android's {@code #AARRGGBB}. Example: {@code #0F08}
     * expands to {@code #00FF0088} and becomes {@code #8800FF00}, green at about 53% opacity.
     * Surrounding whitespace is ignored and {@code transparent} is case-insensitive.
     *
     * @param value color string; {@code null} is treated as empty and rejected
     * @return the ARGB color
     * @throws IllegalArgumentException when the value is not a known name or valid hex color
     */
    static int parse(String value) {
        String trimmed = value == null ? "" : value.trim();
        if ("transparent".equalsIgnoreCase(trimmed)) return Color.TRANSPARENT;
        if ((trimmed.length() == 4 || trimmed.length() == 5) && trimmed.charAt(0) == '#') {
            StringBuilder expanded = new StringBuilder("#");
            for (int i = 1; i < trimmed.length(); i++)
                expanded.append(trimmed.charAt(i)).append(trimmed.charAt(i));
            trimmed = expanded.toString();
        }
        // CSS puts alpha last (#RRGGBBAA); Color.parseColor expects it first (#AARRGGBB).
        if (trimmed.length() == 9 && trimmed.charAt(0) == '#')
            trimmed = "#" + trimmed.substring(7, 9) + trimmed.substring(1, 7);
        try {
            return Color.parseColor(trimmed);
        } catch (IllegalArgumentException error) {
            throw new IllegalArgumentException("Unknown color: \"" + value + "\"", error);
        }
    }
}
