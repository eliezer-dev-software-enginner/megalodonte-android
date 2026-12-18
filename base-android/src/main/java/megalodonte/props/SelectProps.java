package megalodonte.props;

import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;

/** Appearance and search behavior for the native Android selection control. */
public final class SelectProps extends TextProps implements megalodonte.contracts.SelectPropsContract<SelectProps>, DashedBorder<SelectProps> {
    private int borderDash, borderGap;
    @Override public SelectProps borderDashed(int dash, int gap) { DashedBorder.requirePositive(dash, gap); borderDash = dash; borderGap = gap; return this; }
    @Override public boolean isBorderDashed() { return borderDash > 0; }
    @Override public int getBorderDash() { return borderDash; }
    @Override public int getBorderGap() { return borderGap; }
    private boolean searchable, disabled, fillWidth;
    private String bgColor, borderColor;
    private int borderWidth, borderRadius, height = -1;
    private double minWidth = -1, maxWidth = -1;
    private int paddingTop = -1, paddingRight = -1, paddingDown = -1, paddingLeft = -1;

    public SelectProps searchable() { searchable = true; return this; }
    public SelectProps disable() { disabled = true; return this; }
    /** Makes the native selection view fill the width offered by its parent.
     * @return this props object
     */
    public SelectProps fillWidth() { fillWidth = true; return this; }
    public SelectProps bgColor(String value) { bgColor = value; return this; }
    public SelectProps borderColor(String value) { borderColor = value; return this; }
    public SelectProps borderWidth(int value) { borderWidth = nonnegative(value); return this; }
    public SelectProps borderRadius(int value) { borderRadius = nonnegative(value); return this; }
    public SelectProps height(int value) { height = positive(value); return this; }
    public SelectProps minWidth(double value) { minWidth = positive(value); return this; }
    public SelectProps maxWidth(double value) { maxWidth = positive(value); return this; }
    public SelectProps paddingAll(int value) {
        paddingTop = paddingRight = paddingDown = paddingLeft = nonnegative(value); return this;
    }
    public SelectProps paddingTop(int value) { paddingTop = nonnegative(value); return this; }
    public SelectProps paddingRight(int value) { paddingRight = nonnegative(value); return this; }
    public SelectProps paddingDown(int value) { paddingDown = nonnegative(value); return this; }
    public SelectProps paddingLeft(int value) { paddingLeft = nonnegative(value); return this; }
    private static int nonnegative(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative select dimension"); return value;
    }
    private static int positive(int value) {
        if (value <= 0) throw new IllegalArgumentException("Select dimension must be positive"); return value;
    }
    private static double positive(double value) {
        if (!(value > 0)) throw new IllegalArgumentException("Select dimension must be positive"); return value;
    }

    @Override public SelectProps fontSize(int value) { super.fontSize(value); return this; }
    @Override public SelectProps fontSize(ReadableState<Integer> state) { super.fontSize(state); return this; }
    @Override public SelectProps fontSize(State<Integer> state) { super.fontSize(state); return this; }
    @Override public SelectProps fontWeight(String value) { super.fontWeight(value); return this; }
    @Override public SelectProps fontWeight(ReadableState<String> state) { super.fontWeight(state); return this; }
    @Override public SelectProps fontWeight(State<String> state) { super.fontWeight(state); return this; }
    @Override public SelectProps textColor(String value) { super.textColor(value); return this; }
    @Override public SelectProps textColor(ReadableState<String> state) { super.textColor(state); return this; }
    @Override public SelectProps textColor(State<String> state) { super.textColor(state); return this; }
    @Override public SelectProps fontFamily(String value) { super.fontFamily(value); return this; }
    @Override public SelectProps bold() { super.bold(); return this; }
    @Override public SelectProps tone(TextTone value) { super.tone(value); return this; }

    public boolean isSearchable() { return searchable; }
    public boolean isDisabled() { return disabled; }
    public boolean isFillWidth() { return fillWidth; }
    public String getBgColor() { return bgColor; }
    public String getBorderColor() { return borderColor; }
    public int getBorderWidth() { return borderWidth; }
    public int getBorderRadius() { return borderRadius; }
    public int getHeight() { return height; }
    public double getMinWidth() { return minWidth; }
    public double getMaxWidth() { return maxWidth; }
    public int[] getPadding() { return new int[] {paddingTop, paddingRight, paddingDown, paddingLeft}; }
}
