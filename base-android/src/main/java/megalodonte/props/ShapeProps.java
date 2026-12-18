package megalodonte.props;

import java.util.Objects;
import megalodonte.common_platform.LinearGradient;

/**
 * Fill and border of a {@link megalodonte.components.Square} or {@link megalodonte.components.Circle}.
 *
 * <p>Fill priority: gradient, then {@link #bgColor(String)}, then the theme {@code hover}
 * color. The border is drawn when a positive width, a border color or a dashed border
 * is set; its width then defaults to the theme width (at least 1dp) and its color to
 * the theme border color. Lengths are in dp.
 */
public final class ShapeProps implements megalodonte.contracts.ShapePropsContract<ShapeProps>, DashedBorder<ShapeProps> {
    // 0 means "not dashed"; borderDashed only accepts positive values.
    private int borderDash, borderGap;
    /**
     * Draws the border dashed. Also turns the border on, with the theme width (at least
     * 1dp) and border color unless they are set.
     *
     * @param dash length of each dash, in dp; must be positive
     * @param gap space between dashes, in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code dash} or {@code gap} is not positive
     */
    @Override public ShapeProps borderDashed(int dash, int gap) { DashedBorder.requirePositive(dash, gap); borderDash = dash; borderGap = gap; return this; }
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
    private String bgColor, borderColor;
    // 0 = not set: no border (unless colored or dashed) and square corners.
    private int borderWidth, borderRadius;
    private LinearGradient bgGradient;

    /**
     * Sets the solid fill; ignored while a gradient is set.
     *
     * @param value CSS-like color; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code value} is null
     */
    @Override public ShapeProps bgColor(String value) { bgColor = Objects.requireNonNull(value); return this; }
    /**
     * Sets the border color and turns the border on (theme width, at least 1dp, unless set).
     *
     * @param value CSS-like color; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code value} is null
     */
    @Override public ShapeProps borderColor(String value) { borderColor = Objects.requireNonNull(value); return this; }
    /**
     * Sets the border width; a positive value turns the border on (theme border color
     * unless set), 0 leaves it to the color/dash settings.
     *
     * @param value width in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    @Override public ShapeProps borderWidth(int value) { borderWidth = nonnegative(value); return this; }
    /**
     * Corner radius in dp; only squares use it.
     * Unlike other props, 0 means square corners here, not the theme radius.
     *
     * @param value radius in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    @Override public ShapeProps borderRadius(int value) { borderRadius = nonnegative(value); return this; }
    /**
     * Fills the shape with a gradient, taking precedence over {@link #bgColor(String)}.
     *
     * @param gradient the gradient to paint; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code gradient} is null
     */
    @Override public ShapeProps bgGradient(LinearGradient gradient) { bgGradient = Objects.requireNonNull(gradient); return this; }

    /**
     * Solid fill color.
     *
     * @return the color, or {@code null} when unset (theme {@code hover} color)
     */
    @Override public String getBgColor() { return bgColor; }
    /**
     * Border color; a non-null value makes the bridge draw the border.
     *
     * @return the color, or {@code null} when unset (theme border color if the border is on)
     */
    @Override public String getBorderColor() { return borderColor; }
    /**
     * Border width.
     *
     * @return the width in dp; 0 means theme width (at least 1dp) if the border is on
     */
    @Override public int getBorderWidth() { return borderWidth; }
    /**
     * Corner radius applied to squares; circles ignore it.
     *
     * @return the radius in dp, 0 (square corners) by default
     */
    @Override public int getBorderRadius() { return borderRadius; }
    /**
     * Gradient fill; when non-null the bridge paints it instead of the solid color.
     *
     * @return the gradient, or {@code null} when unset
     */
    @Override public LinearGradient getBgGradient() { return bgGradient; }

    /**
     * Validates a length where 0 is meaningful (no border width, square corners).
     *
     * @param value the length in dp
     * @return {@code value}, unchanged
     * @throws IllegalArgumentException if {@code value} is negative
     */
    private static int nonnegative(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative shape dimension");
        return value;
    }
}
