package megalodonte.props;

/**
 * Insets for the native Android Toolbar rendered by {@code MenuBar}.
 *
 * <p>The bridge first clears the Toolbar's own content insets and title margins, then
 * applies these paddings, so unset sides are really 0 (not the Material default of
 * 16dp at the start). Values are in dp.
 */
public final class MenuBarProps implements megalodonte.contracts.MenuBarPropsContract<MenuBarProps> {
    private int paddingTop;
    private int paddingRight;
    private int paddingDown;
    private int paddingLeft;

    /**
     * Sets the same padding on all four sides of the toolbar.
     *
     * @param value padding in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    @Override public MenuBarProps paddingAll(int value) {
        int padding = nonnegative(value);
        paddingTop = paddingRight = paddingDown = paddingLeft = padding;
        return this;
    }
    /**
     * Sets the top padding.
     *
     * @param value padding in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    @Override public MenuBarProps paddingTop(int value) { paddingTop = nonnegative(value); return this; }
    /**
     * Sets the right padding (space after the action items).
     *
     * @param value padding in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    @Override public MenuBarProps paddingRight(int value) { paddingRight = nonnegative(value); return this; }
    /**
     * Sets the bottom padding.
     *
     * @param value padding in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    @Override public MenuBarProps paddingDown(int value) { paddingDown = nonnegative(value); return this; }
    /**
     * Sets the left padding (space before the navigation icon or title).
     *
     * @param value padding in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    @Override public MenuBarProps paddingLeft(int value) { paddingLeft = nonnegative(value); return this; }

    /**
     * Toolbar padding; the bridge multiplies each side by the display density and
     * reorders it to Android's left, top, right, bottom.
     *
     * @return a new array in top, right, bottom, left order, in dp, all 0 by default
     */
    public int[] getPadding() {
        return new int[] {paddingTop, paddingRight, paddingDown, paddingLeft};
    }

    /**
     * Validates a padding value; 0 is allowed and is the default.
     *
     * @param value padding in dp
     * @return {@code value}, unchanged
     * @throws IllegalArgumentException if {@code value} is negative
     */
    private static int nonnegative(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative menu bar padding");
        return value;
    }
}
