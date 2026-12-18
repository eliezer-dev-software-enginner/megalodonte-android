package megalodonte.props;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import megalodonte.base.state.State;

/** Formatting and appearance of the native Android date picker field. */
public final class DatePickerProps implements megalodonte.contracts.DatePickerPropsContract<DatePickerProps>, DashedBorder<DatePickerProps> {
    private int borderDash, borderGap;
    @Override public DatePickerProps borderDashed(int dash, int gap) { DashedBorder.requirePositive(dash, gap); borderDash = dash; borderGap = gap; return this; }
    @Override public boolean isBorderDashed() { return borderDash > 0; }
    @Override public int getBorderDash() { return borderDash; }
    @Override public int getBorderGap() { return borderGap; }
    private DateTimeFormatter formatter;
    private Locale locale;
    private String placeholder = "AAAA-MM-DD", color, bgColor, borderColor;
    private boolean editable;
    private State<LocalDate> valueState;
    private TextTone tone = TextTone.PRIMARY;
    private int fontSize = -1, width = -1, height = -1, borderWidth, borderRadius;
    private int paddingTop = -1, paddingRight = -1, paddingDown = -1, paddingLeft = -1;

    public DatePickerProps formatter(DateTimeFormatter value) { formatter = Objects.requireNonNull(value); return this; }
    public DatePickerProps locale(Locale value) { locale = Objects.requireNonNull(value); return this; }
    public DatePickerProps placeHolder(String value) { placeholder = value; return this; }
    public DatePickerProps editable(Boolean value) { editable = Boolean.TRUE.equals(value); return this; }
    public DatePickerProps editable(boolean value) { editable = value; return this; }
    public DatePickerProps value(State<LocalDate> value) { valueState = Objects.requireNonNull(value); return this; }
    public DatePickerProps pattern(String value) {
        formatter = DateTimeFormatter.ofPattern(value, locale == null ? Locale.getDefault() : locale); return this;
    }
    public DatePickerProps pattern(String value, Locale locale) {
        this.locale = Objects.requireNonNull(locale);
        formatter = DateTimeFormatter.ofPattern(value, locale); return this;
    }
    public DatePickerProps fontSize(int value) { fontSize = positive(value); return this; }
    public DatePickerProps tone(TextTone value) { tone = Objects.requireNonNull(value); return this; }
    public DatePickerProps width(int value) { width = positive(value); return this; }
    public DatePickerProps height(int value) { height = positive(value); return this; }
    public DatePickerProps color(String value) { color = value; return this; }
    public DatePickerProps bgColor(String value) { bgColor = value; return this; }
    public DatePickerProps borderColor(String value) { borderColor = value; return this; }
    public DatePickerProps borderWidth(int value) { borderWidth = nonnegative(value); return this; }
    public DatePickerProps borderRadius(int value) { borderRadius = nonnegative(value); return this; }
    public DatePickerProps paddingAll(int value) {
        paddingTop = paddingRight = paddingDown = paddingLeft = nonnegative(value); return this;
    }
    public DatePickerProps paddingTop(int value) { paddingTop = nonnegative(value); return this; }
    public DatePickerProps paddingRight(int value) { paddingRight = nonnegative(value); return this; }
    public DatePickerProps paddingDown(int value) { paddingDown = nonnegative(value); return this; }
    public DatePickerProps paddingLeft(int value) { paddingLeft = nonnegative(value); return this; }
    private static int positive(int value) {
        if (value <= 0) throw new IllegalArgumentException("Date picker dimension must be positive"); return value;
    }
    private static int nonnegative(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative date picker dimension"); return value;
    }

    public DateTimeFormatter getFormatter() { return formatter; }
    public Locale getLocale() { return locale; }
    public String getPlaceholder() { return placeholder; }
    public boolean isEditable() { return editable; }
    public State<LocalDate> getValueState() { return valueState; }
    public TextTone getTone() { return tone; }
    public int getFontSize() { return fontSize; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public String getColor() { return color; }
    public String getBgColor() { return bgColor; }
    public String getBorderColor() { return borderColor; }
    public int getBorderWidth() { return borderWidth; }
    public int getBorderRadius() { return borderRadius; }
    public int[] getPadding() { return new int[] {paddingTop, paddingRight, paddingDown, paddingLeft}; }
}
