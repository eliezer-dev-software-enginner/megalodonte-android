package megalodonte.props;
import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;
/**
 * Label typography of a native Android {@code CheckBox}.
 *
 * <p>The bridge styles the label like a {@code Text} (theme fallbacks, reactive
 * restyling, tone and centering) and tints the box with the theme primary color.
 * The overrides below only narrow the return type so chains keep {@code CheckboxProps}.
 */
public class CheckboxProps extends TextProps {
    /**
     * Sets a fixed label font size, replacing any reactive size.
     *
     * @param value font size, scaled by the bridge into sp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive
     */
    @Override public CheckboxProps fontSize(int value) { super.fontSize(value); return this; }
    /**
     * Binds the label font size to a state; the bridge restyles the label when it changes.
     *
     * @param state source of the font size; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public CheckboxProps fontSize(ReadableState<Integer> state) { super.fontSize(state); return this; }
    /**
     * Writable-state overload of {@link #fontSize(ReadableState)}.
     *
     * @param state source of the font size; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public CheckboxProps fontSize(State<Integer> state) { super.fontSize(state); return this; }
    /**
     * Sets a fixed label weight, replacing any reactive weight; only {@code "bold"}
     * (case-insensitive) changes the rendering.
     *
     * @param value weight name, or {@code null} for normal
     * @return these props, for chaining
     */
    @Override public CheckboxProps fontWeight(String value) { super.fontWeight(value); return this; }
    /**
     * Binds the label weight to a state; the bridge restyles the label when it changes.
     *
     * @param state source of the weight name; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public CheckboxProps fontWeight(ReadableState<String> state) { super.fontWeight(state); return this; }
    /**
     * Writable-state overload of {@link #fontWeight(ReadableState)}.
     *
     * @param state source of the weight name; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public CheckboxProps fontWeight(State<String> state) { super.fontWeight(state); return this; }
    /**
     * Sets a fixed label color, replacing any reactive color; overrides the tone. The box
     * tint is not affected.
     *
     * @param value CSS-like color, or {@code null} to use the tone
     * @return these props, for chaining
     */
    @Override public CheckboxProps textColor(String value) { super.textColor(value); return this; }
    /**
     * Binds the label color to a state; the bridge restyles the label when it changes.
     *
     * @param state source of the color; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public CheckboxProps textColor(ReadableState<String> state) { super.textColor(state); return this; }
    /**
     * Writable-state overload of {@link #textColor(ReadableState)}.
     *
     * @param state source of the color; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public CheckboxProps textColor(State<String> state) { super.textColor(state); return this; }
    /**
     * Sets the label font family; {@code null} or unset uses the theme typography family.
     *
     * @param value family name passed to {@code Typeface.create}
     * @return these props, for chaining
     */
    @Override public CheckboxProps fontFamily(String value) { super.fontFamily(value); return this; }
    /**
     * Shortcut for {@code fontWeight("bold")}.
     *
     * @return these props, for chaining
     */
    @Override public CheckboxProps bold() { super.bold(); return this; }
    /**
     * Sets the theme color role for the label when no explicit color is set.
     *
     * @param value the tone; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code value} is null
     */
    @Override public CheckboxProps tone(TextTone value) { super.tone(value); return this; }
}
