package megalodonte.props;

/**
 * Fixed cell size, spacing and alignment for a wrapping grid.
 * <p>
 * Every child is measured exactly at the tile size, and the number of columns
 * is derived from the available width: {@code max(1, (width + hGap) / (tileWidth + hGap))}.
 * For example, 360dp of content with 100dp tiles and an 8dp gap gives
 * {@code (360 + 8) / 108 = 3} columns. All lengths are in dp; {@code -1} marks
 * a value that was not set.
 */
public final class GridFlowProps implements megalodonte.contracts.GridFlowPropsContract<GridFlowProps> {
    // -1 = not set; the renderer then uses a 120 x 80 dp tile and no minimum width.
    private double tileWidth = -1, tileHeight = -1, minWidth = -1;
    private int spacingVertical, spacingHorizontal;
    private boolean centerHorizontal;
    /**
     * Sets the size every child is forced to, regardless of its own size.
     * Without this call the renderer uses 120 x 80 dp.
     *
     * @param width tile width in dp; must be positive
     * @param height tile height in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if either value is not positive (NaN included)
     */
    public GridFlowProps tileSize(double width, double height) {
        // !(x > 0) also rejects NaN, which would slip through "x <= 0".
        if (!(width > 0) || !(height > 0)) throw new IllegalArgumentException("Tile size must be positive");
        tileWidth = width; tileHeight = height; return this;
    }
    /**
     * Sets the minimum width of the grid, which also serves as its width when
     * the parent imposes no width limit.
     *
     * @param value minimum width in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive (NaN included)
     */
    public GridFlowProps minWidth(double value) {
        if (!(value > 0)) throw new IllegalArgumentException("Minimum width must be positive");
        minWidth = value; return this;
    }
    /**
     * Uses the same gap between rows and between columns.
     *
     * @param value gap in dp; zero or more
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public GridFlowProps spacingOf(int value) { return spacingVertical(value).spacingHorizontal(value); }
    /**
     * Sets the gap between rows.
     *
     * @param value gap in dp; zero or more (default 0)
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public GridFlowProps spacingVertical(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative spacing");
        spacingVertical = value; return this;
    }
    /**
     * Sets the gap between columns; it also enters the column count formula.
     *
     * @param value gap in dp; zero or more (default 0)
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public GridFlowProps spacingHorizontal(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative spacing");
        spacingHorizontal = value; return this;
    }
    /**
     * Centers the block of columns in the available width instead of
     * aligning it to the left. Every row uses the same start position.
     *
     * @return these props, for chaining
     */
    public GridFlowProps centerHorizontally() { centerHorizontal = true; return this; }
    /**
     * Returns the tile width.
     *
     * @return width in dp, or {@code -1} when unset (the renderer uses 120dp)
     */
    public double getTileWidth() { return tileWidth; }
    /**
     * Returns the tile height.
     *
     * @return height in dp, or {@code -1} when unset (the renderer uses 80dp)
     */
    public double getTileHeight() { return tileHeight; }
    /**
     * Returns the minimum grid width.
     *
     * @return width in dp, or {@code -1} when unset
     */
    public double getMinWidth() { return minWidth; }
    /**
     * Returns the gap between rows.
     *
     * @return gap in dp
     */
    public int getSpacingVertical() { return spacingVertical; }
    /**
     * Returns the gap between columns.
     *
     * @return gap in dp
     */
    public int getSpacingHorizontal() { return spacingHorizontal; }
    /**
     * Tells whether the columns are centered.
     *
     * @return {@code true} after {@link #centerHorizontally()}
     */
    public boolean isCenterHorizontal() { return centerHorizontal; }
}
