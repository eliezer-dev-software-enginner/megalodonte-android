package megalodonte.props;

/**
 * Theme color role matching the desktop text props API.
 *
 * <p>The Android bridge uses the tone only when no explicit text color is set, and
 * maps it to a theme color as documented on each constant.
 */
public enum TextTone {
    /** Main text; theme {@code textPrimary}. The default tone. */
    PRIMARY,
    /** Supporting text such as captions; theme {@code textSecondary}. */
    SECONDARY,
    /**
     * Text of an unavailable element. On Android it uses the same color as SECONDARY
     * ({@code textSecondary}); it does not disable the view.
     */
    DISABLED,
    /**
     * Text placed on dark or accent surfaces; uses the theme {@code background} color so
     * it contrasts with the colored surface behind it.
     */
    INVERTED
}
