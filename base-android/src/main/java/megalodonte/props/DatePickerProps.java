package megalodonte.props;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import megalodonte.base.state.State;

/**
 * Formatting and appearance of the native Android date picker field.
 *
 * <p>The field is an {@code EditText} that shows the selected date with
 * {@link #getFormatter()} (ISO {@code yyyy-MM-dd} when unset) and opens the system
 * {@code DatePickerDialog}. Lengths are in dp. Sentinels: font size, width and height
 * -1 = native/theme default; padding -1 = keep the native padding of that side.
 * Setting a background color, border color, border width, radius or dashed border
 * replaces the native underline with a themed box.
 */
public final class DatePickerProps implements megalodonte.contracts.DatePickerPropsContract<DatePickerProps>, DashedBorder<DatePickerProps> {
    // 0 means "not dashed"; borderDashed only accepts positive values.
    private int borderDash, borderGap;
    /**
     * Draws the field border dashed. Also turns the themed box on, with the theme border
     * width and color unless they are set.
     *
     * @param dash length of each dash, in dp; must be positive
     * @param gap space between dashes, in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code dash} or {@code gap} is not positive
     */
    @Override public DatePickerProps borderDashed(int dash, int gap) { DashedBorder.requirePositive(dash, gap); borderDash = dash; borderGap = gap; return this; }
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
    private DateTimeFormatter formatter;
    private Locale locale;
    private String placeholder = "AAAA-MM-DD", color, bgColor, borderColor;
    private boolean editable;
    private State<LocalDate> valueState;
    private TextTone tone = TextTone.PRIMARY;
    // -1 = not set: theme body font size and native width/height.
    private int fontSize = -1, width = -1, height = -1, borderWidth, borderRadius;
    // -1 = keep the native padding of that side.
    private int paddingTop = -1, paddingRight = -1, paddingDown = -1, paddingLeft = -1;

    /**
     * Sets how the date is displayed and, when editable, parsed back from typed text.
     *
     * @param value the formatter; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code value} is null
     */
    public DatePickerProps formatter(DateTimeFormatter value) { formatter = Objects.requireNonNull(value); return this; }
    /**
     * Stores the locale used by later {@link #pattern(String)} calls. It does not change
     * a formatter that was already built, so call it before {@code pattern(String)}.
     *
     * @param value the locale; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code value} is null
     */
    public DatePickerProps locale(Locale value) { locale = Objects.requireNonNull(value); return this; }
    /**
     * Sets the hint shown while no date is selected, in the theme placeholder color.
     *
     * @param value hint text; {@code null} shows no hint
     * @return these props, for chaining
     */
    public DatePickerProps placeHolder(String value) { placeholder = value; return this; }
    /**
     * Nullable overload of {@link #editable(boolean)}: {@code null} counts as {@code false}.
     *
     * @param value whether the date can be typed
     * @return these props, for chaining
     */
    public DatePickerProps editable(Boolean value) { editable = Boolean.TRUE.equals(value); return this; }
    /**
     * Chooses how the date is entered. When {@code false} (the default) the field is not
     * focusable and a tap opens the dialog. When {@code true} the date is typed and parsed
     * with the formatter when focus leaves (invalid text is reverted), and a long press
     * opens the dialog.
     *
     * @param value whether the date can be typed
     * @return these props, for chaining
     */
    public DatePickerProps editable(boolean value) { editable = value; return this; }
    /**
     * Binds the selected date to a state in both directions: its initial non-null value
     * preselects the date, and every pick or valid edit is written back to it.
     *
     * @param value the state holding the date; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code value} is null
     */
    public DatePickerProps value(State<LocalDate> value) { valueState = Objects.requireNonNull(value); return this; }
    /**
     * Builds the formatter from a {@link DateTimeFormatter#ofPattern(String, Locale)}
     * pattern, using the locale given earlier with {@link #locale(Locale)} or the device
     * default locale.
     *
     * @param value pattern such as {@code "dd/MM/yyyy"}
     * @return these props, for chaining
     * @throws IllegalArgumentException if the pattern is invalid
     * @throws NullPointerException if {@code value} is null
     */
    public DatePickerProps pattern(String value) {
        formatter = DateTimeFormatter.ofPattern(value, locale == null ? Locale.getDefault() : locale); return this;
    }
    /**
     * Builds the formatter from a pattern and also stores {@code locale} for later
     * {@link #pattern(String)} calls.
     *
     * @param value pattern such as {@code "d MMM yyyy"}
     * @param locale locale for month and day names; must not be null
     * @return these props, for chaining
     * @throws IllegalArgumentException if the pattern is invalid
     * @throws NullPointerException if {@code value} or {@code locale} is null
     */
    public DatePickerProps pattern(String value, Locale locale) {
        this.locale = Objects.requireNonNull(locale);
        formatter = DateTimeFormatter.ofPattern(value, locale); return this;
    }
    /**
     * Sets the text size; unset uses the theme body size.
     *
     * @param value font size, scaled by the bridge into sp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive
     */
    public DatePickerProps fontSize(int value) { fontSize = positive(value); return this; }
    /**
     * Sets the theme color role used for the text when {@link #color(String)} is unset.
     *
     * @param value the tone; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code value} is null
     */
    public DatePickerProps tone(TextTone value) { tone = Objects.requireNonNull(value); return this; }
    /**
     * Fixes the field width instead of the native width.
     *
     * @param value width in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive
     */
    public DatePickerProps width(int value) { width = positive(value); return this; }
    /**
     * Fixes the field height instead of the native height.
     *
     * @param value height in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive
     */
    public DatePickerProps height(int value) { height = positive(value); return this; }
    /**
     * Sets the text color, overriding the tone.
     *
     * @param value CSS-like color, or {@code null} to use the tone
     * @return these props, for chaining
     */
    public DatePickerProps color(String value) { color = value; return this; }
    /**
     * Sets the box background and turns the themed box on (theme border width and color
     * unless set).
     *
     * @param value CSS-like color, or {@code null} for the theme surface color
     * @return these props, for chaining
     */
    public DatePickerProps bgColor(String value) { bgColor = value; return this; }
    /**
     * Sets the border color and turns the themed box on (theme surface background).
     *
     * @param value CSS-like color, or {@code null} for the theme border color
     * @return these props, for chaining
     */
    public DatePickerProps borderColor(String value) { borderColor = value; return this; }
    /**
     * Sets the border width; a positive value turns the themed box on, 0 uses the theme width.
     *
     * @param value width in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public DatePickerProps borderWidth(int value) { borderWidth = nonnegative(value); return this; }
    /**
     * Sets the corner radius; a positive value turns the themed box on, 0 uses the theme
     * {@code radiusMd}.
     *
     * @param value radius in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public DatePickerProps borderRadius(int value) { borderRadius = nonnegative(value); return this; }
    /**
     * Sets the same inner padding on all four sides, replacing the native padding.
     *
     * @param value padding in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public DatePickerProps paddingAll(int value) {
        paddingTop = paddingRight = paddingDown = paddingLeft = nonnegative(value); return this;
    }
    /**
     * Sets the top padding; unset sides keep their native padding.
     *
     * @param value padding in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public DatePickerProps paddingTop(int value) { paddingTop = nonnegative(value); return this; }
    /**
     * Sets the right padding; unset sides keep their native padding.
     *
     * @param value padding in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public DatePickerProps paddingRight(int value) { paddingRight = nonnegative(value); return this; }
    /**
     * Sets the bottom padding; unset sides keep their native padding.
     *
     * @param value padding in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public DatePickerProps paddingDown(int value) { paddingDown = nonnegative(value); return this; }
    /**
     * Sets the left padding; unset sides keep their native padding.
     *
     * @param value padding in dp; must not be negative
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public DatePickerProps paddingLeft(int value) { paddingLeft = nonnegative(value); return this; }
    /**
     * Validates a size that must be strictly positive (font size, width, height), so the
     * -1 "unset" sentinel cannot be stored by accident.
     *
     * @param value the size
     * @return {@code value}, unchanged
     * @throws IllegalArgumentException if {@code value} is not positive
     */
    private static int positive(int value) {
        if (value <= 0) throw new IllegalArgumentException("Date picker dimension must be positive"); return value;
    }
    /**
     * Validates a length where 0 is meaningful (border, radius, padding).
     *
     * @param value the length in dp
     * @return {@code value}, unchanged
     * @throws IllegalArgumentException if {@code value} is negative
     */
    private static int nonnegative(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative date picker dimension"); return value;
    }

    /**
     * Formatter used to display and parse the date.
     *
     * @return the formatter, or {@code null} when unset (the bridge then uses ISO {@code yyyy-MM-dd})
     */
    public DateTimeFormatter getFormatter() { return formatter; }
    /**
     * Locale stored by {@link #locale(Locale)} or {@link #pattern(String, Locale)}; the
     * bridge does not read it, it only affects formatters built by {@code pattern}.
     *
     * @return the locale, or {@code null} when unset
     */
    public Locale getLocale() { return locale; }
    /**
     * Hint shown while no date is selected.
     *
     * @return the placeholder, {@code "AAAA-MM-DD"} by default
     */
    public String getPlaceholder() { return placeholder; }
    /**
     * Whether the date is typed (with a long press opening the dialog) or picked by tapping.
     *
     * @return {@code false} by default
     */
    public boolean isEditable() { return editable; }
    /**
     * Two-way bound date state.
     *
     * @return the state, or {@code null} when the date is not bound
     */
    public State<LocalDate> getValueState() { return valueState; }
    /**
     * Theme color role for the text when no explicit color is set.
     *
     * @return the tone, PRIMARY by default
     */
    public TextTone getTone() { return tone; }
    /**
     * Text size before platform scaling.
     *
     * @return the size, or -1 when unset (theme body size)
     */
    public int getFontSize() { return fontSize; }
    /**
     * Fixed width; applied only when positive.
     *
     * @return the width in dp, or -1 when unset (native width)
     */
    public int getWidth() { return width; }
    /**
     * Fixed height; applied only when positive.
     *
     * @return the height in dp, or -1 when unset (native height)
     */
    public int getHeight() { return height; }
    /**
     * Explicit text color.
     *
     * @return the color, or {@code null} to use the tone
     */
    public String getColor() { return color; }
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
     * Inner padding per side; the bridge keeps the native padding for any side holding -1.
     *
     * @return a new array in top, right, bottom, left order, in dp, with -1 for unset sides
     */
    public int[] getPadding() { return new int[] {paddingTop, paddingRight, paddingDown, paddingLeft}; }
}
