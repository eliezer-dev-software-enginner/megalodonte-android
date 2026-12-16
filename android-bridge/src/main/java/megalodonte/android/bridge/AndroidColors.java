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
    private AndroidColors() { }

    static int parse(String value) {
        String trimmed = value == null ? "" : value.trim();
        if ("transparent".equalsIgnoreCase(trimmed)) return Color.TRANSPARENT;
        if ((trimmed.length() == 4 || trimmed.length() == 5) && trimmed.charAt(0) == '#') {
            StringBuilder expanded = new StringBuilder("#");
            for (int i = 1; i < trimmed.length(); i++)
                expanded.append(trimmed.charAt(i)).append(trimmed.charAt(i));
            trimmed = expanded.toString();
        }
        if (trimmed.length() == 9 && trimmed.charAt(0) == '#')
            trimmed = "#" + trimmed.substring(7, 9) + trimmed.substring(1, 7);
        try {
            return Color.parseColor(trimmed);
        } catch (IllegalArgumentException error) {
            throw new IllegalArgumentException("Unknown color: \"" + value + "\"", error);
        }
    }
}
