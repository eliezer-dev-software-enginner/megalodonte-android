package megalodonte.props;

/**
 * Appearance of an absolutely positioned native surface.
 * <p>
 * Besides the {@link LayoutProps} options (size, limits, padding, click), a
 * {@code Canva} always paints a rounded background: the {@code bgColor} or the
 * theme {@code background} color, with the theme radius {@code radiusMd} when
 * no radius is set. The border is drawn only when {@link #borderWidth(int)} is
 * positive or {@link #borderDashed(int, int)} was called; lengths are in dp.
 * Spacing and alignment from {@link LayoutProps} have no effect here.
 */
public final class CanvaProps extends LayoutProps<CanvaProps> implements megalodonte.contracts.CanvaPropsContract<CanvaProps>, DashedBorder<CanvaProps> {
    // borderDash 0 = solid border.
    private int borderDash, borderGap;
    /**
     * Draws the border dashed and turns it on, using the theme width (at least
     * 1dp) when {@link #borderWidth(int)} is 0.
     *
     * @param dash length of each dash in dp; must be positive
     * @param gap space between dashes in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code dash} or {@code gap} is not positive
     */
    @Override public CanvaProps borderDashed(int dash, int gap) { DashedBorder.requirePositive(dash, gap); borderDash = dash; borderGap = gap; return this; }
    /**
     * Tells whether {@link #borderDashed(int, int)} was called.
     *
     * @return {@code true} for a dashed border
     */
    @Override public boolean isBorderDashed() { return borderDash > 0; }
    /**
     * Returns the dash length.
     *
     * @return dash length in dp, or 0 for a solid border
     */
    @Override public int getBorderDash() { return borderDash; }
    /**
     * Returns the space between dashes.
     *
     * @return gap in dp, or 0 for a solid border
     */
    @Override public int getBorderGap() { return borderGap; }
    private String borderColor;
    // 0 = not set: no border unless dashed; radius falls back to the theme radiusMd.
    private int borderWidth, borderRadius;
    /**
     * Sets the border color. Unlike {@code CardProps}, a color alone does not
     * draw a border: it needs a positive width or a dashed border.
     *
     * @param value CSS color, or {@code null} for the theme {@code border} color
     * @return these props, for chaining
     */
    public CanvaProps borderColor(String value) { borderColor = value; return this; }
    /**
     * Sets the border thickness; a positive value turns the border on.
     *
     * @param value width in dp; zero or more (0 = no solid border)
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public CanvaProps borderWidth(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative border width");
        borderWidth = value; return this;
    }
    /**
     * Sets the corner radius of the background. Zero does not give square
     * corners: it means "use the theme radius {@code radiusMd}".
     *
     * @param value radius in dp; zero or more
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public CanvaProps borderRadius(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative border radius");
        borderRadius = value; return this;
    }
    /**
     * Returns the border color.
     *
     * @return CSS color, or {@code null} for the theme {@code border} color
     */
    public String getBorderColor() { return borderColor; }
    /**
     * Returns the border thickness.
     *
     * @return width in dp; 0 when not set
     */
    public int getBorderWidth() { return borderWidth; }
    /**
     * Returns the corner radius.
     *
     * @return radius in dp; 0 means the theme radius
     */
    public int getBorderRadius() { return borderRadius; }
}
