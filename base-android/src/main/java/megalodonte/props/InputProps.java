package megalodonte.props;
import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;
/**
 * Appearance and keyboard behavior of a native Android text field ({@code Input}).
 *
 * <p>The {@link Variant#PLAIN} variant renders a bare {@code EditText}; FILLED and
 * OUTLINED wrap it in a Material {@code TextInputLayout}, which changes how label,
 * background and border are applied (see each setter). Lengths are in dp. Sentinels:
 * width/height -1 = fill parent, -2 = wrap content; max/min sizes -1 = no limit;
 * padding -1 = keep the native padding of that side.
 */
public class InputProps extends TextProps implements megalodonte.contracts.InputPropsContract<InputProps>, DashedBorder<InputProps> {
    // 0 means "not dashed"; borderDashed only accepts positive values.
    private int borderDash, borderGap;
    /**
     * Draws the border dashed. Only the PLAIN variant honors it, where it also turns the
     * custom background and border on (theme width when {@link #borderWidth(int)} is
     * unset); Material FILLED/OUTLINED boxes always draw a solid stroke.
     *
     * @param dash length of each dash, in dp; must be positive
     * @param gap space between dashes, in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code dash} or {@code gap} is not positive
     */
    @Override public InputProps borderDashed(int dash, int gap) { DashedBorder.requirePositive(dash, gap); borderDash = dash; borderGap = gap; return this; }
    /**
     * Tells the bridge whether to stroke the PLAIN field border with dashes.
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
    /** Field decoration: a bare EditText (PLAIN) or a Material filled/outlined box with a floating label. */
    public enum Variant { PLAIN, FILLED, OUTLINED }
    /**
     * Keyboard action key. DEFAULT shows "done" on single-line fields and a plain Enter
     * (new line) on multiline fields.
     */
    public enum ImeAction { DEFAULT, DONE, NEXT, PREVIOUS, GO, SEARCH, SEND }

    private String placeholder = "";
    private String label = "";
    private boolean editable = true;
    private boolean disabled;
    // -1 = MATCH_PARENT (fill parent width by default), -2 = WRAP_CONTENT.
    private int width = -1, height = -2;
    // -1 = no limit.
    private int maxWidth = -1, minHeight = -1, maxHeight = -1;
    private String bgColor, borderColor;
    private int borderWidth, borderRadius;
    // -1 = keep the native padding of that side.
    private int paddingTop = -1, paddingRight = -1, paddingDown = -1, paddingLeft = -1;
    private Variant variant = Variant.PLAIN;
    private ImeAction imeAction = ImeAction.DEFAULT;
    /**
     * Sets the hint shown while the field is empty, in the theme placeholder color.
     *
     * @param value hint text; {@code null} is stored as is and shows no hint
     * @return these props, for chaining
     */
    public InputProps placeHolder(String value) { placeholder = value; return this; }
    /**
     * Sets the floating label of the Material box. Ignored by the PLAIN variant, which
     * has no label (use {@link #placeHolder(String)} there).
     *
     * @param value label text; {@code null} is stored as an empty string
     * @return these props, for chaining
     */
    public InputProps label(String value) { label = value == null ? "" : value; return this; }
    /**
     * Chooses between a bare field and a Material box.
     *
     * @param value the variant; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code value} is null
     */
    public InputProps variant(Variant value) { variant = java.util.Objects.requireNonNull(value); return this; }
    /**
     * Shortcut for {@code variant(Variant.FILLED)}.
     *
     * @return these props, for chaining
     */
    public InputProps filled() { return variant(Variant.FILLED); }
    /**
     * Shortcut for {@code variant(Variant.OUTLINED)}.
     *
     * @return these props, for chaining
     */
    public InputProps outlined() { return variant(Variant.OUTLINED); }
    /**
     * Sets the keyboard action key. Pressing it emits a {@code keyboardAction} event whose
     * default (move focus for NEXT/PREVIOUS, hide the keyboard for DONE) runs only if the
     * handler invokes it.
     *
     * @param value the action; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code value} is null
     */
    public InputProps imeAction(ImeAction value) { imeAction = java.util.Objects.requireNonNull(value); return this; }
    /**
     * Allows or blocks typing. A non-editable field still looks enabled and can be
     * focused and selected; the bridge only removes its key listener. Compare {@link #disable()}.
     *
     * @param value {@code false} to make the text read-only
     * @return these props, for chaining
     */
    public InputProps editable(boolean value) { editable = value; return this; }
    /**
     * Disables the native field (grayed out, no focus or input). There is no way to
     * re-enable it through these props.
     *
     * @return these props, for chaining
     */
    public InputProps disable() { disabled = true; return this; }
    /**
     * Fixes the field width instead of filling the parent.
     *
     * @param value width in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive
     */
    public InputProps width(int value) { if (value <= 0) throw new IllegalArgumentException("Input width must be positive"); width = value; return this; }
    /**
     * Makes the field as wide as its parent (the default), undoing {@link #width(int)}.
     *
     * @return these props, for chaining
     */
    public InputProps fillWidth() { width = -1; return this; }
    /**
     * Fixes the field height.
     *
     * @param value height in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive
     */
    public InputProps height(int value) { if (value <= 0) throw new IllegalArgumentException("Input height must be positive"); height = value; return this; }
    /**
     * Limits how wide the field (and its Material box) can grow.
     *
     * @param value maximum width in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive
     */
    public InputProps maxWidth(int value) { if (value <= 0) throw new IllegalArgumentException("Maximum width must be positive"); maxWidth = value; return this; }
    /**
     * Sets a minimum height. On a multiline field with wrap-content height, setting this
     * (or {@link #maxHeight(int)}) disables the 120dp default height.
     *
     * @param value minimum height in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive
     */
    public InputProps minHeight(int value) { if (value <= 0) throw new IllegalArgumentException("Minimum height must be positive"); minHeight = value; return this; }
    /**
     * Sets a maximum height. On a multiline field with wrap-content height, setting this
     * (or {@link #minHeight(int)}) disables the 120dp default height.
     *
     * @param value maximum height in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive
     */
    public InputProps maxHeight(int value) { if (value <= 0) throw new IllegalArgumentException("Maximum height must be positive"); maxHeight = value; return this; }
    /**
     * Makes the field as tall as its parent ({@code MATCH_PARENT}).
     *
     * @return these props, for chaining
     */
    public InputProps fillHeight() { height = -1; return this; }
    /**
     * Sets the background color. On PLAIN it turns the custom background and border on
     * (theme border width and color unless set); on FILLED/OUTLINED it sets the box background.
     *
     * @param value CSS-like color, or {@code null} for the default
     * @return these props, for chaining
     */
    public InputProps bgColor(String value) { bgColor = value; return this; }
    /**
     * Sets the border color. On PLAIN it turns the custom background and border on
     * (theme surface background); on FILLED/OUTLINED it is the box stroke color,
     * which otherwise defaults to the theme primary color.
     *
     * @param value CSS-like color, or {@code null} for the default
     * @return these props, for chaining
     */
    public InputProps borderColor(String value) { borderColor = value; return this; }
    /**
     * Sets the border width; 0 keeps the default (theme width on PLAIN, Material stroke
     * on the boxes). A positive value also turns the PLAIN custom border on.
     *
     * @param value width in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public InputProps borderWidth(int value) { if (value < 0) throw new IllegalArgumentException("Negative border width"); borderWidth = value; return this; }
    /**
     * Sets the corner radius; 0 keeps the default (theme {@code radiusMd} on PLAIN,
     * Material shape on the boxes). A positive value also turns the PLAIN custom border on.
     *
     * @param value radius in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public InputProps borderRadius(int value) { if (value < 0) throw new IllegalArgumentException("Negative border radius"); borderRadius = value; return this; }
    /**
     * Sets the same inner padding on all four sides, replacing the native padding.
     *
     * @param value padding in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public InputProps paddingAll(int value) { paddingTop = paddingRight = paddingDown = paddingLeft = padding(value); return this; }
    /**
     * Sets the top padding; the other sides keep their native padding unless set.
     *
     * @param value padding in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public InputProps paddingTop(int value) { paddingTop = padding(value); return this; }
    /**
     * Sets the right padding; the other sides keep their native padding unless set.
     *
     * @param value padding in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public InputProps paddingRight(int value) { paddingRight = padding(value); return this; }
    /**
     * Sets the bottom padding; the other sides keep their native padding unless set.
     *
     * @param value padding in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public InputProps paddingDown(int value) { paddingDown = padding(value); return this; }
    /**
     * Sets the left padding; the other sides keep their native padding unless set.
     *
     * @param value padding in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public InputProps paddingLeft(int value) { paddingLeft = padding(value); return this; }
    /**
     * Validates a padding value. Rejecting negatives also keeps callers from storing
     * the -1 "native padding" sentinel by accident.
     *
     * @param value padding in dp
     * @return {@code value}, unchanged
     * @throws IllegalArgumentException if {@code value} is negative
     */
    private int padding(int value) { if (value < 0) throw new IllegalArgumentException("Negative padding"); return value; }
    /**
     * Sets a fixed font size, replacing any reactive size; unset uses the theme body size.
     *
     * @param value font size, scaled by the bridge into sp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive
     */
    @Override public InputProps fontSize(int value) { super.fontSize(value); return this; }
    /**
     * Binds the font size to a state; the bridge restyles the field whenever it changes.
     *
     * @param state source of the font size; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public InputProps fontSize(ReadableState<Integer> state) { super.fontSize(state); return this; }
    /**
     * Writable-state overload of {@link #fontSize(ReadableState)}.
     *
     * @param state source of the font size; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public InputProps fontSize(State<Integer> state) { super.fontSize(state); return this; }
    /**
     * Sets a fixed font weight, replacing any reactive weight; only {@code "bold"}
     * (case-insensitive) changes the rendering.
     *
     * @param value weight name, or {@code null} for normal
     * @return these props, for chaining
     */
    @Override public InputProps fontWeight(String value) { super.fontWeight(value); return this; }
    /**
     * Binds the font weight to a state; the bridge restyles the field whenever it changes.
     *
     * @param state source of the weight name; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public InputProps fontWeight(ReadableState<String> state) { super.fontWeight(state); return this; }
    /**
     * Writable-state overload of {@link #fontWeight(ReadableState)}.
     *
     * @param state source of the weight name; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public InputProps fontWeight(State<String> state) { super.fontWeight(state); return this; }
    /**
     * Sets a fixed text color, replacing any reactive color; overrides the tone color.
     *
     * @param value CSS-like color, or {@code null} to use the tone
     * @return these props, for chaining
     */
    @Override public InputProps textColor(String value) { super.textColor(value); return this; }
    /**
     * Binds the text color to a state; the bridge restyles the field whenever it changes.
     *
     * @param state source of the color; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public InputProps textColor(ReadableState<String> state) { super.textColor(state); return this; }
    /**
     * Writable-state overload of {@link #textColor(ReadableState)}.
     *
     * @param state source of the color; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public InputProps textColor(State<String> state) { super.textColor(state); return this; }
    /**
     * Sets the font family; {@code null} or unset uses the theme typography family.
     *
     * @param value family name passed to {@code Typeface.create}
     * @return these props, for chaining
     */
    @Override public InputProps fontFamily(String value) { super.fontFamily(value); return this; }
    /**
     * Shortcut for {@code fontWeight("bold")}.
     *
     * @return these props, for chaining
     */
    @Override public InputProps bold() { super.bold(); return this; }
    /**
     * Sets the theme color role used for the text when no explicit color is set. On the
     * Material boxes the tone color is also used for the floating label.
     *
     * @param value the tone; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code value} is null
     */
    @Override public InputProps tone(TextTone value) { super.tone(value); return this; }
    /**
     * Hint text shown while the field is empty.
     *
     * @return the placeholder, empty by default
     */
    public String getPlaceholder() { return placeholder; }
    /**
     * Floating label for the Material variants; unused by PLAIN.
     *
     * @return the label, never {@code null}, empty by default
     */
    public String getLabel() { return label; }
    /**
     * Decoration variant; anything other than PLAIN makes the bridge wrap the field in a
     * Material {@code TextInputLayout}.
     *
     * @return the variant, PLAIN by default
     */
    public Variant getVariant() { return variant; }
    /**
     * Keyboard action key the bridge maps to an {@code EditorInfo} IME action.
     *
     * @return the action, DEFAULT by default
     */
    public ImeAction getImeAction() { return imeAction; }
    /**
     * Whether typing is allowed; when {@code false} the bridge removes the key listener.
     *
     * @return {@code true} by default
     */
    public boolean isEditable() { return editable; }
    /**
     * Whether the native field is disabled.
     *
     * @return {@code true} after {@link #disable()}; {@code false} by default
     */
    public boolean isDisabled() { return disabled; }
    /**
     * Width for the layout params; negative values are passed through as Android constants.
     *
     * @return the width in dp, or -1 (fill parent, the default)
     */
    public int getWidth() { return width; }
    /**
     * Height for the layout params. -1 fills the parent; -2 wraps content, except that a
     * multiline field without min/max height gets 120dp.
     *
     * @return the height in dp, -1 (fill parent) or -2 (wrap content, the default)
     */
    public int getHeight() { return height; }
    /**
     * Maximum width applied to the field and its Material box.
     *
     * @return the width in dp, or -1 when unlimited (the default)
     */
    public int getMaxWidth() { return maxWidth; }
    /**
     * Minimum height applied to the field.
     *
     * @return the height in dp, or -1 when unset (the default)
     */
    public int getMinHeight() { return minHeight; }
    /**
     * Maximum height applied to the field.
     *
     * @return the height in dp, or -1 when unlimited (the default)
     */
    public int getMaxHeight() { return maxHeight; }
    /**
     * Background color; see {@link #bgColor(String)} for how each variant uses it.
     *
     * @return the color, or {@code null} for the default (theme surface on a styled PLAIN field)
     */
    public String getBgColor() { return bgColor; }
    /**
     * Border color; see {@link #borderColor(String)} for how each variant uses it.
     *
     * @return the color, or {@code null} for the default (theme border on PLAIN, primary on the boxes)
     */
    public String getBorderColor() { return borderColor; }
    /**
     * Border width.
     *
     * @return the width in dp, 0 when unset (theme or Material default)
     */
    public int getBorderWidth() { return borderWidth; }
    /**
     * Corner radius.
     *
     * @return the radius in dp, 0 when unset (theme {@code radiusMd} or Material default)
     */
    public int getBorderRadius() { return borderRadius; }
    /**
     * Inner padding per side; the bridge keeps the native padding for any side holding -1.
     *
     * @return a new array in top, right, bottom, left order, in dp, with -1 for unset sides
     */
    public int[] getPadding() { return new int[] { paddingTop, paddingRight, paddingDown, paddingLeft }; }
}
