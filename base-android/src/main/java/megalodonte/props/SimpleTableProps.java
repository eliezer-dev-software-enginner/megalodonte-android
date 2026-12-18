package megalodonte.props;

/**
 * Theme-aware colors and dimensions for a native Android SimpleTable.
 *
 * <p>Every color is optional: {@code null} makes the bridge fall back to the theme role
 * named in each getter. Lengths are in dp.
 */
public final class SimpleTableProps implements megalodonte.contracts.SimpleTablePropsContract<SimpleTableProps>, DashedBorder<SimpleTableProps> {
    // 0 means "not dashed"; borderDashed only accepts positive values.
    private int borderDash, borderGap;
    /**
     * Draws the table outline dashed. Also turns the outline on, with the theme width
     * (at least 1dp) when {@link #borderWidth(int)} is unset.
     *
     * @param dash length of each dash, in dp; must be positive
     * @param gap space between dashes, in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code dash} or {@code gap} is not positive
     */
    @Override public SimpleTableProps borderDashed(int dash, int gap) { DashedBorder.requirePositive(dash, gap); borderDash = dash; borderGap = gap; return this; }
    /**
     * Tells the bridge whether to stroke the outline with dashes.
     *
     * @return {@code true} once {@link #borderDashed(int, int)} was called
     */
    @Override public boolean isBorderDashed() { return borderDash > 0; }
    /**
     * Dash length used when the outline is dashed.
     *
     * @return the dash length in dp, or 0 when the outline is solid
     */
    @Override public int getBorderDash() { return borderDash; }
    /**
     * Gap between dashes used when the outline is dashed.
     *
     * @return the gap in dp, or 0 when the outline is solid
     */
    @Override public int getBorderGap() { return borderGap; }
    // null = no limit.
    private Double maxWidth, maxHeight;
    private String bgColor, headerBgColor, headerTextColor, borderColor;
    private String rowEvenColor, rowOddColor, rowHoverColor, selectionColor;
    private String focusColor, rowTextColor, separatorColor;
    // 0 = not set: theme width/radius for the outline, wrap content for the header.
    private int borderWidth, borderRadius, headerHeight;
    private boolean striped = true;
    /**
     * Caps the width of the scrollable table; wider content scrolls horizontally.
     *
     * @param value maximum width in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive or is NaN
     */
    public SimpleTableProps maxWidth(double value) { maxWidth = positive(value); return this; }
    /**
     * Caps the height of the scrollable table; taller content scrolls vertically.
     *
     * @param value maximum height in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive or is NaN
     */
    public SimpleTableProps maxHeight(double value) { maxHeight = positive(value); return this; }
    /**
     * Sets the color behind the rows (visible around the rounded outline and below the last row).
     *
     * @param value CSS-like color, or {@code null} for the theme background
     * @return these props, for chaining
     */
    public SimpleTableProps bgColor(String value) { bgColor = value; return this; }
    /**
     * Sets the header row background.
     *
     * @param value CSS-like color, or {@code null} for the theme surface color
     * @return these props, for chaining
     */
    public SimpleTableProps headerBgColor(String value) { headerBgColor = value; return this; }
    /**
     * Sets the header text color (header cells are always bold).
     *
     * @param value CSS-like color, or {@code null} for the theme secondary text color
     * @return these props, for chaining
     */
    public SimpleTableProps headerTextColor(String value) { headerTextColor = value; return this; }
    /**
     * Sets the outline color. Unlike most props, this alone does not draw the outline:
     * it needs {@link #borderWidth(int)} or {@link #borderDashed(int, int)}.
     *
     * @param value CSS-like color, or {@code null} for the theme border color
     * @return these props, for chaining
     */
    public SimpleTableProps borderColor(String value) { borderColor = value; return this; }
    /**
     * Sets the outline width; a positive value turns the outline on, 0 leaves it off
     * (unless dashed).
     *
     * @param value width in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public SimpleTableProps borderWidth(int value) { borderWidth = nonnegative(value); return this; }
    /**
     * Sets the corner radius of the table background; 0 uses the theme {@code radiusMd}.
     *
     * @param value radius in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public SimpleTableProps borderRadius(int value) { borderRadius = nonnegative(value); return this; }
    /**
     * Turns alternating row colors on (the default) or off. When off, every row uses
     * the even-row color.
     *
     * @param value {@code false} to paint all rows alike
     * @return these props, for chaining
     */
    public SimpleTableProps striped(boolean value) { striped = value; return this; }
    /**
     * Sets the color of even rows (0-based index: the 1st, 3rd, ... data rows), and of
     * every row when not striped.
     *
     * @param value CSS-like color, or {@code null} for the theme surface color
     * @return these props, for chaining
     */
    public SimpleTableProps rowEvenColor(String value) { rowEvenColor = value; return this; }
    /**
     * Sets the color of odd rows (0-based index: the 2nd, 4th, ... data rows) when striped.
     *
     * @param value CSS-like color, or {@code null} for the theme background color
     * @return these props, for chaining
     */
    public SimpleTableProps rowOddColor(String value) { rowOddColor = value; return this; }
    /**
     * Sets the touch feedback (ripple) color of data rows; Android has no mouse hover here.
     *
     * @param value CSS-like color, or {@code null} for the theme hover color
     * @return these props, for chaining
     */
    public SimpleTableProps rowHoverColor(String value) { rowHoverColor = value; return this; }
    /**
     * Sets the background of the selected (last tapped) row; it wins over the stripe colors.
     *
     * @param value CSS-like color, or {@code null} for the theme selection color
     * @return these props, for chaining
     */
    public SimpleTableProps selectionColor(String value) { selectionColor = value; return this; }
    /**
     * Sets the background of a row while it has keyboard focus.
     *
     * @param value CSS-like color, or {@code null} for the theme focus ring color
     * @return these props, for chaining
     */
    public SimpleTableProps focusColor(String value) { focusColor = value; return this; }
    /**
     * Sets the text color of data cells.
     *
     * @param value CSS-like color, or {@code null} for the theme primary text color
     * @return these props, for chaining
     */
    public SimpleTableProps rowTextColor(String value) { rowTextColor = value; return this; }
    /**
     * Sets the color of the 1dp line drawn between rows.
     *
     * @param value CSS-like color, or {@code null} for the theme border color
     * @return these props, for chaining
     */
    public SimpleTableProps separatorColor(String value) { separatorColor = value; return this; }
    /**
     * Fixes the header row height instead of wrapping its text.
     *
     * @param value height in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive
     */
    public SimpleTableProps headerHeight(int value) { headerHeight = positiveInt(value); return this; }
    /**
     * Validates a maximum size. Written as {@code !(value > 0)} so NaN is rejected too.
     *
     * @param value the size in dp
     * @return {@code value}, unchanged
     * @throws IllegalArgumentException if {@code value} is not positive or is NaN
     */
    private static double positive(double value) {
        if (!(value > 0)) throw new IllegalArgumentException("Table dimension must be positive"); return value;
    }
    /**
     * Validates an integer size that must be strictly positive, since 0 is the "unset" value.
     *
     * @param value the size in dp
     * @return {@code value}, unchanged
     * @throws IllegalArgumentException if {@code value} is not positive
     */
    private static int positiveInt(int value) {
        if (value <= 0) throw new IllegalArgumentException("Table dimension must be positive"); return value;
    }
    /**
     * Validates a length where 0 means "use the default".
     *
     * @param value the length in dp
     * @return {@code value}, unchanged
     * @throws IllegalArgumentException if {@code value} is negative
     */
    private static int nonnegative(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative table dimension"); return value;
    }
    /**
     * Maximum width of the table scroll area.
     *
     * @return the width in dp, or {@code null} when unlimited
     */
    public Double getMaxWidth() { return maxWidth; }
    /**
     * Maximum height of the table scroll area.
     *
     * @return the height in dp, or {@code null} when unlimited
     */
    public Double getMaxHeight() { return maxHeight; }
    /**
     * Table background color.
     *
     * @return the color, or {@code null} for the theme background
     */
    public String getBgColor() { return bgColor; }
    /**
     * Header row background color.
     *
     * @return the color, or {@code null} for the theme surface color
     */
    public String getHeaderBgColor() { return headerBgColor; }
    /**
     * Header text color.
     *
     * @return the color, or {@code null} for the theme secondary text color
     */
    public String getHeaderTextColor() { return headerTextColor; }
    /**
     * Outline color, used only when the outline is on.
     *
     * @return the color, or {@code null} for the theme border color
     */
    public String getBorderColor() { return borderColor; }
    /**
     * Outline width.
     *
     * @return the width in dp; 0 means no outline unless dashed
     */
    public int getBorderWidth() { return borderWidth; }
    /**
     * Corner radius of the table background.
     *
     * @return the radius in dp, 0 when unset (theme {@code radiusMd})
     */
    public int getBorderRadius() { return borderRadius; }
    /**
     * Whether odd rows use {@link #getRowOddColor()}.
     *
     * @return {@code true} by default
     */
    public boolean isStriped() { return striped; }
    /**
     * Color of even rows (and all rows when not striped).
     *
     * @return the color, or {@code null} for the theme surface color
     */
    public String getRowEvenColor() { return rowEvenColor; }
    /**
     * Color of odd rows when striped.
     *
     * @return the color, or {@code null} for the theme background color
     */
    public String getRowOddColor() { return rowOddColor; }
    /**
     * Ripple color of data rows.
     *
     * @return the color, or {@code null} for the theme hover color
     */
    public String getRowHoverColor() { return rowHoverColor; }
    /**
     * Background of the selected row.
     *
     * @return the color, or {@code null} for the theme selection color
     */
    public String getSelectionColor() { return selectionColor; }
    /**
     * Background of the focused row.
     *
     * @return the color, or {@code null} for the theme focus ring color
     */
    public String getFocusColor() { return focusColor; }
    /**
     * Text color of data cells.
     *
     * @return the color, or {@code null} for the theme primary text color
     */
    public String getRowTextColor() { return rowTextColor; }
    /**
     * Color of the line between rows.
     *
     * @return the color, or {@code null} for the theme border color
     */
    public String getSeparatorColor() { return separatorColor; }
    /**
     * Fixed header row height.
     *
     * @return the height in dp, or 0 when unset (the header wraps its text)
     */
    public int getHeaderHeight() { return headerHeight; }
}
