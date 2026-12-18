package megalodonte.props;

import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;

/**
 * Appearance and search behavior for the native Android selection control.
 *
 * <p>The bridge renders a {@code Spinner} by default and an {@code AutoCompleteTextView}
 * when {@link #searchable()} is set. Text props inherited from {@link TextProps} style
 * the option rows (and the typed text of a searchable select). Lengths are in dp.
 * Sentinels: height, minWidth and maxWidth -1 = not set; padding -1 = keep the native
 * padding of that side. Setting a background color, border color, positive border width
 * or radius, or a dashed border replaces the native background with a themed box.
 */
public final class SelectProps extends TextProps implements megalodonte.contracts.SelectPropsContract<SelectProps>, DashedBorder<SelectProps> {
    // 0 means "not dashed"; borderDashed only accepts positive values.
    private int borderDash, borderGap;
    /**
     * Draws the border dashed. Also turns the themed box on, with the theme border width
     * and color unless they are set.
     *
     * @param dash length of each dash, in dp; must be positive
     * @param gap space between dashes, in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code dash} or {@code gap} is not positive
     */
    @Override public SelectProps borderDashed(int dash, int gap) { DashedBorder.requirePositive(dash, gap); borderDash = dash; borderGap = gap; return this; }
    /**
     * Tells the bridge whether to stroke the border with dashes.
     *
     * @return {@code true} once {@link #borderDashed(int, int)} was called
     */
    @Override public boolean isBorderDashed() { return borderDash > 0; }
    /**
     * Dash length used when the border is dashed.
     *
     * @return the dash length in dp, or 0 when the border is solid
     */
    @Override public int getBorderDash() { return borderDash; }
    /**
     * Gap between dashes used when the border is dashed.
     *
     * @return the gap in dp, or 0 when the border is solid
     */
    @Override public int getBorderGap() { return borderGap; }
    private boolean searchable, disabled, fillWidth;
    private String bgColor, borderColor;
    // height -1 = native height.
    private int borderWidth, borderRadius, height = -1;
    // -1 = no limit.
    private double minWidth = -1, maxWidth = -1;
    // -1 = keep the native padding of that side.
    private int paddingTop = -1, paddingRight = -1, paddingDown = -1, paddingLeft = -1;

    /**
     * Renders a text field that filters the options as the user types (an
     * {@code AutoCompleteTextView} whose dropdown opens on tap) instead of a spinner.
     *
     * @return these props, for chaining
     */
    public SelectProps searchable() { searchable = true; return this; }
    /**
     * Disables the native control so the selection cannot be changed. There is no way
     * to re-enable it through these props.
     *
     * @return these props, for chaining
     */
    public SelectProps disable() { disabled = true; return this; }
    /** Makes the native selection view fill the width offered by its parent.
     * @return this props object
     */
    public SelectProps fillWidth() { fillWidth = true; return this; }
    /**
     * Sets the box background and turns the themed box on (theme border width and color
     * unless set).
     *
     * @param value CSS-like color, or {@code null} for the theme surface color
     * @return these props, for chaining
     */
    public SelectProps bgColor(String value) { bgColor = value; return this; }
    /**
     * Sets the border color and turns the themed box on (theme surface background).
     *
     * @param value CSS-like color, or {@code null} for the theme border color
     * @return these props, for chaining
     */
    public SelectProps borderColor(String value) { borderColor = value; return this; }
    /**
     * Sets the border width; a positive value turns the themed box on, 0 uses the theme width.
     *
     * @param value width in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public SelectProps borderWidth(int value) { borderWidth = nonnegative(value); return this; }
    /**
     * Sets the corner radius; a positive value turns the themed box on, 0 uses the theme
     * {@code radiusMd}.
     *
     * @param value radius in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public SelectProps borderRadius(int value) { borderRadius = nonnegative(value); return this; }
    /**
     * Fixes the control height instead of the native height.
     *
     * @param value height in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive
     */
    public SelectProps height(int value) { height = positive(value); return this; }
    /**
     * Sets the minimum width of the control.
     *
     * @param value minimum width in dp (rounded to a whole dp); must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive or is NaN
     */
    public SelectProps minWidth(double value) { minWidth = positive(value); return this; }
    /**
     * Caps the control width, also when the parent offers more space.
     *
     * @param value maximum width in dp (rounded to a whole dp); must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive or is NaN
     */
    public SelectProps maxWidth(double value) { maxWidth = positive(value); return this; }
    /**
     * Sets the same inner padding on all four sides, replacing the native padding. A
     * spinner keeps at least 36dp on the right to leave room for its arrow.
     *
     * @param value padding in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public SelectProps paddingAll(int value) {
        paddingTop = paddingRight = paddingDown = paddingLeft = nonnegative(value); return this;
    }
    /**
     * Sets the top padding; unset sides keep their native padding.
     *
     * @param value padding in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public SelectProps paddingTop(int value) { paddingTop = nonnegative(value); return this; }
    /**
     * Sets the right padding; on a spinner values below 36dp are raised to 36dp to keep
     * the arrow visible.
     *
     * @param value padding in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public SelectProps paddingRight(int value) { paddingRight = nonnegative(value); return this; }
    /**
     * Sets the bottom padding; unset sides keep their native padding.
     *
     * @param value padding in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public SelectProps paddingDown(int value) { paddingDown = nonnegative(value); return this; }
    /**
     * Sets the left padding; unset sides keep their native padding.
     *
     * @param value padding in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public SelectProps paddingLeft(int value) { paddingLeft = nonnegative(value); return this; }
    /**
     * Validates a length where 0 is meaningful (border, radius, padding).
     *
     * @param value the length in dp
     * @return {@code value}, unchanged
     * @throws IllegalArgumentException if {@code value} is negative
     */
    private static int nonnegative(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative select dimension"); return value;
    }
    /**
     * Validates an integer size that must be strictly positive, so the -1 "unset"
     * sentinel cannot be stored by accident.
     *
     * @param value the size in dp
     * @return {@code value}, unchanged
     * @throws IllegalArgumentException if {@code value} is not positive
     */
    private static int positive(int value) {
        if (value <= 0) throw new IllegalArgumentException("Select dimension must be positive"); return value;
    }
    /**
     * Validates a fractional size. Written as {@code !(value > 0)} so NaN is rejected too.
     *
     * @param value the size in dp
     * @return {@code value}, unchanged
     * @throws IllegalArgumentException if {@code value} is not positive or is NaN
     */
    private static double positive(double value) {
        if (!(value > 0)) throw new IllegalArgumentException("Select dimension must be positive"); return value;
    }

    /**
     * Sets a fixed font size for the options, replacing any reactive size; unset uses
     * the theme body size.
     *
     * @param value font size, scaled by the bridge into sp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive
     */
    @Override public SelectProps fontSize(int value) { super.fontSize(value); return this; }
    /**
     * Binds the font size to a state; the bridge restyles the control whenever it changes.
     *
     * @param state source of the font size; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public SelectProps fontSize(ReadableState<Integer> state) { super.fontSize(state); return this; }
    /**
     * Writable-state overload of {@link #fontSize(ReadableState)}.
     *
     * @param state source of the font size; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public SelectProps fontSize(State<Integer> state) { super.fontSize(state); return this; }
    /**
     * Sets a fixed font weight, replacing any reactive weight; only {@code "bold"}
     * (case-insensitive) changes the rendering.
     *
     * @param value weight name, or {@code null} for normal
     * @return these props, for chaining
     */
    @Override public SelectProps fontWeight(String value) { super.fontWeight(value); return this; }
    /**
     * Binds the font weight to a state; the bridge restyles the control whenever it changes.
     *
     * @param state source of the weight name; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public SelectProps fontWeight(ReadableState<String> state) { super.fontWeight(state); return this; }
    /**
     * Writable-state overload of {@link #fontWeight(ReadableState)}.
     *
     * @param state source of the weight name; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public SelectProps fontWeight(State<String> state) { super.fontWeight(state); return this; }
    /**
     * Sets a fixed text color, replacing any reactive color. It overrides the tone and
     * also tints the spinner arrow.
     *
     * @param value CSS-like color, or {@code null} to use the tone
     * @return these props, for chaining
     */
    @Override public SelectProps textColor(String value) { super.textColor(value); return this; }
    /**
     * Binds the text color to a state; the bridge restyles the control whenever it changes.
     *
     * @param state source of the color; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public SelectProps textColor(ReadableState<String> state) { super.textColor(state); return this; }
    /**
     * Writable-state overload of {@link #textColor(ReadableState)}.
     *
     * @param state source of the color; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public SelectProps textColor(State<String> state) { super.textColor(state); return this; }
    /**
     * Sets the font family; {@code null} or unset uses the theme typography family.
     *
     * @param value family name passed to {@code Typeface.create}
     * @return these props, for chaining
     */
    @Override public SelectProps fontFamily(String value) { super.fontFamily(value); return this; }
    /**
     * Shortcut for {@code fontWeight("bold")}.
     *
     * @return these props, for chaining
     */
    @Override public SelectProps bold() { super.bold(); return this; }
    /**
     * Sets the theme color role for the text and the spinner arrow when no explicit
     * color is set.
     *
     * @param value the tone; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code value} is null
     */
    @Override public SelectProps tone(TextTone value) { super.tone(value); return this; }

    /**
     * Whether the bridge renders a filtering text field instead of a spinner.
     *
     * @return {@code false} by default
     */
    public boolean isSearchable() { return searchable; }
    /**
     * Whether the native control is disabled.
     *
     * @return {@code true} after {@link #disable()}; {@code false} by default
     */
    public boolean isDisabled() { return disabled; }
    /**
     * Whether the control width is {@code MATCH_PARENT}.
     *
     * @return {@code true} after {@link #fillWidth()}; {@code false} by default
     */
    public boolean isFillWidth() { return fillWidth; }
    /**
     * Box background color.
     *
     * @return the color, or {@code null} (theme surface when the box is on)
     */
    public String getBgColor() { return bgColor; }
    /**
     * Box border color.
     *
     * @return the color, or {@code null} (theme border color when the box is on)
     */
    public String getBorderColor() { return borderColor; }
    /**
     * Box border width.
     *
     * @return the width in dp, 0 when unset (theme width when the box is on)
     */
    public int getBorderWidth() { return borderWidth; }
    /**
     * Box corner radius.
     *
     * @return the radius in dp, 0 when unset (theme {@code radiusMd} when the box is on)
     */
    public int getBorderRadius() { return borderRadius; }
    /**
     * Fixed control height; applied only when positive.
     *
     * @return the height in dp, or -1 when unset (native height)
     */
    public int getHeight() { return height; }
    /**
     * Minimum control width; applied only when positive.
     *
     * @return the width in dp, or -1 when unset
     */
    public double getMinWidth() { return minWidth; }
    /**
     * Maximum control width; applied only when positive.
     *
     * @return the width in dp, or -1 when unlimited
     */
    public double getMaxWidth() { return maxWidth; }
    /**
     * Inner padding per side; the bridge keeps the native padding for any side holding -1.
     *
     * @return a new array in top, right, bottom, left order, in dp, with -1 for unset sides
     */
    public int[] getPadding() { return new int[] {paddingTop, paddingRight, paddingDown, paddingLeft}; }
}
