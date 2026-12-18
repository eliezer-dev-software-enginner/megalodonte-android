package megalodonte.props;

/**
 * Sizing and appearance for a native Android Card.
 * <p>
 * The card is rendered as a {@code FrameLayout} with a rounded
 * {@code GradientDrawable} background and an elevation shadow. Lengths are in dp.
 * Unset values fall back to the theme: background {@code surface} color, corner
 * radius {@code border().radiusMd()}, border color {@code border} and padding
 * {@code padding().xs()} on each side not set explicitly. Unlike
 * {@link LayoutProps}, this class is not generic and does not share its sentinel
 * conventions: width and height use {@code -2} only as "not fixed".
 */
public final class CardProps implements megalodonte.contracts.CardPropsContract<CardProps>,
        megalodonte.contracts.GradientBackgroundContract<CardProps>, DashedBorder<CardProps> {
    private boolean fillWidth, fillHeight;
    // width/height -2 = wrap content; borderWidth/borderRadius 0 = use the theme value.
    private int width = -2, height = -2, borderWidth, borderRadius;
    private String bgColor, borderColor;
    private megalodonte.common_platform.LinearGradient bgGradient;
    private int elevation = 4;
    // borderDash 0 = solid border.
    private int borderDash, borderGap;
    private int[] cornerRadii;
    // -1 = side not set: the renderer uses the theme padding (xs) for it.
    private int paddingTop = -1, paddingRight = -1, paddingDown = -1, paddingLeft = -1;

    /**
     * Makes the card as wide as its parent. It wins over {@link #width(int)}
     * whatever the call order, because the flag is checked first.
     *
     * @return these props, for chaining
     */
    public CardProps fillWidth() { fillWidth = true; return this; }
    /**
     * Makes the card as tall as its parent; its content is then stretched to
     * the card height as well. Wins over {@link #height(int)}.
     *
     * @return these props, for chaining
     */
    public CardProps fillHeight() { fillHeight = true; return this; }
    /**
     * Sets a fixed width, ignored while {@link #fillWidth()} is on.
     *
     * @param value width in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is zero or negative
     */
    public CardProps width(int value) { width = positive(value); return this; }
    /**
     * Sets a fixed width from a fractional dp value, rounded to the nearest
     * whole dp (so {@code 0.4} rounds to 0 and is rejected).
     *
     * @param value width in dp; must round to a positive integer
     * @return these props, for chaining
     * @throws IllegalArgumentException if the rounded value is not positive
     */
    public CardProps width(double value) { return width((int) Math.round(value)); }
    /**
     * Sets a fixed height, ignored while {@link #fillHeight()} is on.
     *
     * @param value height in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is zero or negative
     */
    public CardProps height(int value) { height = positive(value); return this; }
    /**
     * Sets the solid background color; a {@link #bgGradient} takes precedence.
     *
     * @param value CSS color, or {@code null} for the theme {@code surface} color
     * @return these props, for chaining
     */
    public CardProps bgColor(String value) { bgColor = value; return this; }
    /**
     * Sets the border color. A non-null color alone already turns the border
     * on, using the theme border width (at least 1dp).
     *
     * @param value CSS color, or {@code null} for the theme {@code border} color
     * @return these props, for chaining
     */
    public CardProps borderColor(String value) { borderColor = value; return this; }
    /**
     * Sets the border thickness; a positive value turns the border on.
     *
     * @param value width in dp; 0 (default) means "theme width if the border is on"
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public CardProps borderWidth(int value) { borderWidth = nonnegative(value); return this; }
    /**
     * Draws the border dashed and turns it on, even without a border color or width.
     *
     * @param dash length of each dash in dp; must be positive
     * @param gap space between dashes in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code dash} or {@code gap} is not positive
     */
    @Override public CardProps borderDashed(int dash, int gap) { DashedBorder.requirePositive(dash, gap); borderDash = dash; borderGap = gap; return this; }
    /**
     * Tells whether {@link #borderDashed(int, int)} was called.
     *
     * @return {@code true} when the border is dashed, {@code false} for a solid (or absent) border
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
    /**
     * Shadow depth in dp (default 4); 0 draws a flat card.
     *
     * @param value elevation in dp; zero or more
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    @Override public CardProps elevation(int value) { elevation = nonnegative(value); return this; }
    /**
     * Returns the shadow depth applied with {@code View.setElevation}.
     *
     * @return elevation in dp (default 4)
     */
    public int getElevation() { return elevation; }
    /**
     * Rounds all corners equally and discards any per-corner radii set before.
     * Zero does not make the corners square: it means "use the theme radius"
     * ({@code radiusMd}). For square corners use
     * {@code borderRadius(0, 0, 0, 0)}.
     *
     * @param value radius in dp; zero or more
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public CardProps borderRadius(int value) { borderRadius = nonnegative(value); cornerRadii = null; return this; }
    /**
     * Rounds each corner separately, in CSS order: top-left, top-right,
     * bottom-right, bottom-left. Zero keeps that corner square. Per-corner
     * radii take precedence over {@link #borderRadius(int)} until that method
     * is called again.
     *
     * @param topLeft top-left radius in dp; zero or more
     * @param topRight top-right radius in dp; zero or more
     * @param bottomRight bottom-right radius in dp; zero or more
     * @param bottomLeft bottom-left radius in dp; zero or more
     * @return these props, for chaining
     * @throws IllegalArgumentException if any radius is negative
     */
    public CardProps borderRadius(int topLeft, int topRight, int bottomRight, int bottomLeft) {
        cornerRadii = new int[] {nonnegative(topLeft), nonnegative(topRight),
            nonnegative(bottomRight), nonnegative(bottomLeft)};
        return this;
    }
    /**
     * Takes precedence over {@link #bgColor(String)}; see GradientBackgroundContract for shortcuts.
     *
     * @param gradient linear gradient painted as the card background
     * @return these props, for chaining
     * @throws NullPointerException if {@code gradient} is {@code null}
     */
    @Override public CardProps bgGradient(megalodonte.common_platform.LinearGradient gradient) {
        bgGradient = java.util.Objects.requireNonNull(gradient); return this;
    }
    /**
     * Sets the same padding on all four sides. Unlike {@link LayoutProps#paddingAll(int)},
     * it overwrites every side, so it also replaces per-side values set earlier.
     *
     * @param value padding in dp; zero or more
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public CardProps paddingAll(int value) {
        paddingTop = paddingRight = paddingDown = paddingLeft = nonnegative(value); return this;
    }
    /**
     * Sets the top padding; unset sides use the theme padding.
     *
     * @param value padding in dp; zero or more
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public CardProps paddingTop(int value) { paddingTop = nonnegative(value); return this; }
    /**
     * Sets the right padding; unset sides use the theme padding.
     *
     * @param value padding in dp; zero or more
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public CardProps paddingRight(int value) { paddingRight = nonnegative(value); return this; }
    /**
     * Sets the bottom ("down") padding; unset sides use the theme padding.
     *
     * @param value padding in dp; zero or more
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public CardProps paddingDown(int value) { paddingDown = nonnegative(value); return this; }
    /**
     * Sets the left padding; unset sides use the theme padding.
     *
     * @param value padding in dp; zero or more
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public CardProps paddingLeft(int value) { paddingLeft = nonnegative(value); return this; }
    /**
     * Validates a fixed card dimension; zero is rejected because it would hide the card.
     *
     * @param value requested size in dp
     * @return {@code value} unchanged
     * @throws IllegalArgumentException if {@code value} is zero or negative
     */
    private static int positive(int value) {
        if (value <= 0) throw new IllegalArgumentException("Card dimension must be positive"); return value;
    }
    /**
     * Validates padding, border, radius and elevation values, which may be zero.
     *
     * @param value requested value in dp
     * @return {@code value} unchanged
     * @throws IllegalArgumentException if {@code value} is negative
     */
    private static int nonnegative(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative card dimension"); return value;
    }

    /**
     * Tells whether the card fills its parent's width.
     *
     * @return {@code true} after {@link #fillWidth()}
     */
    public boolean hasFillWidth() { return fillWidth; }
    /**
     * Tells whether the card fills its parent's height.
     *
     * @return {@code true} after {@link #fillHeight()}
     */
    public boolean hasFillHeight() { return fillHeight; }
    /**
     * Tells whether the renderer should use {@link #getWidth()} as an exact size.
     *
     * @return {@code true} when a width was set and {@link #fillWidth()} was not
     */
    public boolean hasFixedWidth() { return width > 0 && !fillWidth; }
    /**
     * Tells whether a fixed height was set. The renderer still checks
     * {@link #hasFillHeight()} first.
     *
     * @return {@code true} when a positive height was set
     */
    public boolean hasFixedHeight() { return height > 0; }
    /**
     * Returns the fixed width.
     *
     * @return width in dp, or {@code -2} when not set (the card wraps its content)
     */
    public int getWidth() { return width; }
    /**
     * Returns the fixed height.
     *
     * @return height in dp, or {@code -2} when not set (the card wraps its content)
     */
    public int getHeight() { return height; }
    /**
     * Returns the solid background color.
     *
     * @return CSS color, or {@code null} for the theme {@code surface} color
     */
    public String getBgColor() { return bgColor; }
    /**
     * Returns the border color.
     *
     * @return CSS color, or {@code null} for the theme {@code border} color
     */
    public String getBorderColor() { return borderColor; }
    /**
     * Returns the border thickness.
     *
     * @return width in dp; 0 means the theme width is used when the border is on
     */
    public int getBorderWidth() { return borderWidth; }
    /**
     * Returns the uniform corner radius, ignored when {@link #hasCornerRadii()} is true.
     *
     * @return radius in dp; 0 means the theme radius ({@code radiusMd})
     */
    public int getBorderRadius() { return borderRadius; }
    /**
     * Tells whether per-corner radii replace the uniform radius.
     *
     * @return {@code true} after {@link #borderRadius(int, int, int, int)} and
     *         before a later {@link #borderRadius(int)}
     */
    public boolean hasCornerRadii() { return cornerRadii != null; }
    /**
     * Per-corner radii (top-left, top-right, bottom-right, bottom-left) or null.
     *
     * @return a defensive copy of the four radii in dp, or {@code null} when not set
     */
    public int[] getCornerRadii() { return cornerRadii == null ? null : cornerRadii.clone(); }
    /**
     * Returns the background gradient.
     *
     * @return the gradient, or {@code null} when the solid color is used
     */
    @Override public megalodonte.common_platform.LinearGradient getBgGradient() { return bgGradient; }
    /**
     * Returns the raw padding per side; the renderer replaces each {@code -1}
     * with the theme padding {@code xs}.
     *
     * @return a new array of four dp values (top, right, down, left), {@code -1} for unset sides
     */
    public int[] getPadding() { return new int[] {paddingTop, paddingRight, paddingDown, paddingLeft}; }
}
