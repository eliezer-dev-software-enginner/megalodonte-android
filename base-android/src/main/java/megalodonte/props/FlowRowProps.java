package megalodonte.props;

/**
 * Sizing, spacing and alignment for a wrapping horizontal layout.
 * <p>
 * Children are placed left to right and start a new line when the next child
 * would pass the available width. {@code spacingOf} is the horizontal gap and,
 * unless {@link #verticalSpacing(double)} is set, also the gap between lines.
 * {@code centerHorizontally()} centers each line separately; vertical alignment
 * is not used. Without {@code bgColor} the surface paints the theme background.
 */
public final class FlowRowProps extends LayoutProps<FlowRowProps> implements megalodonte.contracts.FlowRowPropsContract<FlowRowProps> {
    // -1 = not set: the gap between lines follows getSpacing().
    private double verticalSpacing = -1;
    private boolean fillWidth;
    /**
     * Sets the gap between wrapped lines, independent of the horizontal spacing.
     * Fractional values are kept: the renderer rounds only after multiplying by
     * the display density (1.5dp at density 2 gives 3px).
     *
     * @param value gap in dp; zero or more
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public FlowRowProps verticalSpacing(double value) {
        if (value < 0) throw new IllegalArgumentException("Negative vertical spacing");
        verticalSpacing = value; return this;
    }
    /**
     * Makes the flow as wide as its parent, so lines wrap at the parent's width.
     * Also records a flag that the renderer checks before the width; that flag
     * stays on even if {@code hugWidth()} or {@code width(...)} is called later.
     *
     * @return these props, for chaining
     */
    @Override public FlowRowProps fillWidth() { fillWidth = true; return super.fillWidth(); }
    /**
     * Returns the effective gap between lines.
     *
     * @return the value from {@link #verticalSpacing(double)} in dp, or
     *         {@link #getSpacing()} when it was not set
     */
    public double getVerticalSpacing() { return verticalSpacing < 0 ? getSpacing() : verticalSpacing; }
    /**
     * Tells whether {@link #fillWidth()} was called.
     *
     * @return {@code true} when the flow fills its parent's width
     */
    public boolean hasFillWidth() { return fillWidth; }
}
