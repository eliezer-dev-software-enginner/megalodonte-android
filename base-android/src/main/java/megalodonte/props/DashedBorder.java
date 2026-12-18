package megalodonte.props;

/**
 * Props whose border can be drawn dashed. Calling {@code borderDashed} turns the
 * border on, like {@code borderColor}, with the theme width when none is set.
 *
 * @param <P> the props type, returned for chaining
 */
public interface DashedBorder<P> {
    /** Draws the border dashed with the given dash and gap lengths in dp. */
    P borderDashed(int dash, int gap);

    /** Draws the border dashed, 4dp dashes 4dp apart. */
    default P borderDashed() { return borderDashed(4, 4); }

    boolean isBorderDashed();
    int getBorderDash();
    int getBorderGap();

    /** Rejects a dash or gap that is not positive. */
    static void requirePositive(int dash, int gap) {
        if (dash <= 0 || gap <= 0) throw new IllegalArgumentException("Border dash and gap must be positive");
    }
}
