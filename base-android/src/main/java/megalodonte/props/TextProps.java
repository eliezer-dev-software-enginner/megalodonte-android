package megalodonte.props;

import java.util.Objects;
import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;

/**
 * Typography of a native Android {@code TextView}: size, weight, color, family, tone
 * and alignment. Also the base class of the props of other text-bearing controls
 * (button, input, select, checkbox, switch), which reuse these values.
 *
 * <p>Size, weight and color can be fixed or bound to a state. The two forms are
 * mutually exclusive: setting one clears the other, and the bridge reads the state
 * when it is present and subscribes to it to restyle the view. Unset values fall back
 * to the theme (body size, typography family, the color of {@link #getTone()}).
 */
public class TextProps implements megalodonte.contracts.TextPropsContract<TextProps> {
    private Integer fontSize;
    private ReadableState<Integer> fontSizeState;
    private String fontWeight;
    private ReadableState<String> fontWeightState;
    private String textColor;
    private ReadableState<String> textColorState;
    private String fontFamily;
    private TextTone tone = TextTone.PRIMARY;
    private boolean centered;
    /**
     * Sets a fixed font size and drops any reactive size.
     *
     * @param value font size, scaled by the bridge and applied in sp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive
     */
    public TextProps fontSize(int value) {
        if (value <= 0) throw new IllegalArgumentException("Font size must be positive");
        fontSize = value;
        fontSizeState = null;
        return this;
    }
    /**
     * Fixed font size, used only when no reactive size is bound.
     *
     * @return the size before platform scaling, or {@code null} when unset (theme body size)
     */
    public Integer getFontSize() { return fontSize; }
    /**
     * Binds the font size to a state and drops any fixed size. The state value is not
     * validated; a {@code null} value falls back to the theme body size.
     *
     * @param state source of the font size; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    public TextProps fontSize(ReadableState<Integer> state) {
        fontSizeState = Objects.requireNonNull(state);
        fontSize = null;
        return this;
    }
    /**
     * Writable-state overload of {@link #fontSize(ReadableState)}; it exists so a
     * {@code State} argument is not ambiguous with other overloads.
     *
     * @param state source of the font size; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    public TextProps fontSize(State<Integer> state) {
        return fontSize((ReadableState<Integer>) state);
    }
    /**
     * Reactive font size; when non-null the bridge reads it instead of {@link #getFontSize()}.
     *
     * @return the bound state, or {@code null} when the size is fixed or unset
     */
    public ReadableState<Integer> getFontSizeState() { return fontSizeState; }
    /**
     * Sets a fixed font weight and drops any reactive weight. The Android renderer only
     * distinguishes {@code "bold"} (case-insensitive) from normal; values such as
     * {@code "600"} render as normal.
     *
     * @param value weight name, or {@code null} for normal
     * @return these props, for chaining
     */
    public TextProps fontWeight(String value) { fontWeight = value; fontWeightState = null; return this; }
    /**
     * Binds the font weight to a state and drops any fixed weight.
     *
     * @param state source of the weight name; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    public TextProps fontWeight(ReadableState<String> state) {
        fontWeightState = Objects.requireNonNull(state); fontWeight = null; return this;
    }
    /**
     * Writable-state overload of {@link #fontWeight(ReadableState)}.
     *
     * @param state source of the weight name; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    public TextProps fontWeight(State<String> state) { return fontWeight((ReadableState<String>) state); }
    /**
     * Fixed font weight, used only when no reactive weight is bound.
     *
     * @return the weight name, or {@code null} when unset (normal)
     */
    public String getFontWeight() { return fontWeight; }
    /**
     * Reactive font weight; when non-null the bridge reads it instead of {@link #getFontWeight()}.
     *
     * @return the bound state, or {@code null} when the weight is fixed or unset
     */
    public ReadableState<String> getFontWeightState() { return fontWeightState; }
    /**
     * Sets a fixed text color and drops any reactive color. An explicit color overrides
     * the {@link #tone(TextTone)} color.
     *
     * @param value CSS-like color (for example {@code "#333333"}), or {@code null} to use the tone
     * @return these props, for chaining
     */
    public TextProps textColor(String value) { textColor = value; textColorState = null; return this; }
    /**
     * Binds the text color to a state and drops any fixed color. A {@code null} state
     * value falls back to the tone color.
     *
     * @param state source of the color; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    public TextProps textColor(ReadableState<String> state) {
        textColorState = Objects.requireNonNull(state); textColor = null; return this;
    }
    /**
     * Writable-state overload of {@link #textColor(ReadableState)}.
     *
     * @param state source of the color; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    public TextProps textColor(State<String> state) { return textColor((ReadableState<String>) state); }
    /**
     * Fixed text color, used only when no reactive color is bound.
     *
     * @return the color, or {@code null} when unset (tone color)
     */
    public String getTextColor() { return textColor; }
    /**
     * Reactive text color; when non-null the bridge reads it instead of {@link #getTextColor()}.
     *
     * @return the bound state, or {@code null} when the color is fixed or unset
     */
    public ReadableState<String> getTextColorState() { return textColorState; }
    /**
     * Sets the font family. A {@code null} or unset family uses the theme typography
     * family; a blank family (from either source) uses the platform default typeface.
     *
     * @param value family name passed to {@code Typeface.create}
     * @return these props, for chaining
     */
    public TextProps fontFamily(String value) { fontFamily = value; return this; }
    /**
     * Font family override.
     *
     * @return the family, or {@code null} when the theme family applies
     */
    public String getFontFamily() { return fontFamily; }
    /**
     * Shortcut for {@code fontWeight("bold")}; like it, drops any reactive weight.
     *
     * @return these props, for chaining
     */
    public TextProps bold() { return fontWeight("bold"); }
    /**
     * Sets the theme color role used when no explicit text color is set: PRIMARY uses
     * the theme primary text color, SECONDARY and DISABLED the secondary text color,
     * INVERTED the theme background color (for text on dark or accent surfaces).
     *
     * @param value the tone; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code value} is null
     */
    public TextProps tone(TextTone value) { tone = Objects.requireNonNull(value); return this; }
    /**
     * Theme color role for the text.
     *
     * @return the tone, PRIMARY by default
     */
    public TextTone getTone() { return tone; }
    /**
     * Centers every line of the text, including wrapped lines of a long paragraph.
     * There is no setter to undo it.
     *
     * @return these props, for chaining
     */
    public TextProps center() { centered = true; return this; }
    /**
     * Whether the bridge centers the text horizontally (gravity and text alignment).
     *
     * @return {@code true} after {@link #center()}; {@code false} (start-aligned) by default
     */
    public boolean isCentered() { return centered; }
}
