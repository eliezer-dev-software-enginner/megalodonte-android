package megalodonte.props;

/**
 * Props whose border can be drawn dashed. Calling {@code borderDashed} turns the
 * border on by itself, even where {@code borderColor} alone does not (tables,
 * canvases, filled buttons), using the theme width (at least 1dp) when no
 * {@code borderWidth} is set. Material {@code filled()} and {@code outlined()}
 * inputs keep their solid box: there it is ignored.
 *
 * <p>The bridge passes dash and gap, converted to pixels, to
 * {@code GradientDrawable.setStroke}. A dash length of 0 is the "solid border" state,
 * which is why implementations report {@link #isBorderDashed()} as {@code getBorderDash() > 0}.
 *
 * @param <P> the props type, returned for chaining
 */
public interface DashedBorder<P> {
    /**
     * Draws the border dashed with the given dash and gap lengths in dp.
     *
     * @param dash length of each dash, in dp; must be positive
     * @param gap space between dashes, in dp; must be positive
     * @return the props, for chaining
     * @throws IllegalArgumentException if {@code dash} or {@code gap} is not positive
     */
    P borderDashed(int dash, int gap);

    /**
     * Draws the border dashed, 4dp dashes 4dp apart.
     *
     * @return the props, for chaining
     */
    default P borderDashed() { return borderDashed(4, 4); }

    /**
     * Whether the border is dashed; the bridge also treats {@code true} as a request to
     * draw the border at all.
     *
     * @return {@code true} once {@link #borderDashed(int, int)} was called
     */
    boolean isBorderDashed();
    /**
     * Dash length.
     *
     * @return the dash length in dp, or 0 when the border is solid
     */
    int getBorderDash();
    /**
     * Space between dashes.
     *
     * @return the gap in dp, or 0 when the border is solid
     */
    int getBorderGap();

    /**
     * Rejects a dash or gap that is not positive. Shared by the implementations so a
     * 0 dash, which would mean "solid", cannot be stored through {@code borderDashed}.
     *
     * @param dash proposed dash length, in dp
     * @param gap proposed gap length, in dp
     * @throws IllegalArgumentException if {@code dash} or {@code gap} is not positive
     */
    static void requirePositive(int dash, int gap) {
        if (dash <= 0 || gap <= 0) throw new IllegalArgumentException("Border dash and gap must be positive");
    }
}
