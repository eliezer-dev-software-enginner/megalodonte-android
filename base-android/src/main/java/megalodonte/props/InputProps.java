package megalodonte.props;
import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;
public class InputProps extends TextProps implements megalodonte.contracts.InputPropsContract<InputProps>, DashedBorder<InputProps> {
    private int borderDash, borderGap;
    @Override public InputProps borderDashed(int dash, int gap) { DashedBorder.requirePositive(dash, gap); borderDash = dash; borderGap = gap; return this; }
    @Override public boolean isBorderDashed() { return borderDash > 0; }
    @Override public int getBorderDash() { return borderDash; }
    @Override public int getBorderGap() { return borderGap; }
    public enum Variant { PLAIN, FILLED, OUTLINED }
    public enum ImeAction { DEFAULT, DONE, NEXT, PREVIOUS, GO, SEARCH, SEND }

    private String placeholder = "";
    private String label = "";
    private boolean editable = true;
    private boolean disabled;
    private int width = -1, height = -2;
    private int maxWidth = -1, minHeight = -1, maxHeight = -1;
    private String bgColor, borderColor;
    private int borderWidth, borderRadius;
    private int paddingTop = -1, paddingRight = -1, paddingDown = -1, paddingLeft = -1;
    private Variant variant = Variant.PLAIN;
    private ImeAction imeAction = ImeAction.DEFAULT;
    public InputProps placeHolder(String value) { placeholder = value; return this; }
    public InputProps label(String value) { label = value == null ? "" : value; return this; }
    public InputProps variant(Variant value) { variant = java.util.Objects.requireNonNull(value); return this; }
    public InputProps filled() { return variant(Variant.FILLED); }
    public InputProps outlined() { return variant(Variant.OUTLINED); }
    public InputProps imeAction(ImeAction value) { imeAction = java.util.Objects.requireNonNull(value); return this; }
    public InputProps editable(boolean value) { editable = value; return this; }
    public InputProps disable() { disabled = true; return this; }
    public InputProps width(int value) { if (value <= 0) throw new IllegalArgumentException("Input width must be positive"); width = value; return this; }
    public InputProps fillWidth() { width = -1; return this; }
    public InputProps height(int value) { if (value <= 0) throw new IllegalArgumentException("Input height must be positive"); height = value; return this; }
    public InputProps maxWidth(int value) { if (value <= 0) throw new IllegalArgumentException("Maximum width must be positive"); maxWidth = value; return this; }
    public InputProps minHeight(int value) { if (value <= 0) throw new IllegalArgumentException("Minimum height must be positive"); minHeight = value; return this; }
    public InputProps maxHeight(int value) { if (value <= 0) throw new IllegalArgumentException("Maximum height must be positive"); maxHeight = value; return this; }
    public InputProps fillHeight() { height = -1; return this; }
    public InputProps bgColor(String value) { bgColor = value; return this; }
    public InputProps borderColor(String value) { borderColor = value; return this; }
    public InputProps borderWidth(int value) { if (value < 0) throw new IllegalArgumentException("Negative border width"); borderWidth = value; return this; }
    public InputProps borderRadius(int value) { if (value < 0) throw new IllegalArgumentException("Negative border radius"); borderRadius = value; return this; }
    public InputProps paddingAll(int value) { paddingTop = paddingRight = paddingDown = paddingLeft = padding(value); return this; }
    public InputProps paddingTop(int value) { paddingTop = padding(value); return this; }
    public InputProps paddingRight(int value) { paddingRight = padding(value); return this; }
    public InputProps paddingDown(int value) { paddingDown = padding(value); return this; }
    public InputProps paddingLeft(int value) { paddingLeft = padding(value); return this; }
    private int padding(int value) { if (value < 0) throw new IllegalArgumentException("Negative padding"); return value; }
    @Override public InputProps fontSize(int value) { super.fontSize(value); return this; }
    @Override public InputProps fontSize(ReadableState<Integer> state) { super.fontSize(state); return this; }
    @Override public InputProps fontSize(State<Integer> state) { super.fontSize(state); return this; }
    @Override public InputProps fontWeight(String value) { super.fontWeight(value); return this; }
    @Override public InputProps fontWeight(ReadableState<String> state) { super.fontWeight(state); return this; }
    @Override public InputProps fontWeight(State<String> state) { super.fontWeight(state); return this; }
    @Override public InputProps textColor(String value) { super.textColor(value); return this; }
    @Override public InputProps textColor(ReadableState<String> state) { super.textColor(state); return this; }
    @Override public InputProps textColor(State<String> state) { super.textColor(state); return this; }
    @Override public InputProps fontFamily(String value) { super.fontFamily(value); return this; }
    @Override public InputProps bold() { super.bold(); return this; }
    @Override public InputProps tone(TextTone value) { super.tone(value); return this; }
    public String getPlaceholder() { return placeholder; }
    public String getLabel() { return label; }
    public Variant getVariant() { return variant; }
    public ImeAction getImeAction() { return imeAction; }
    public boolean isEditable() { return editable; }
    public boolean isDisabled() { return disabled; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public int getMaxWidth() { return maxWidth; }
    public int getMinHeight() { return minHeight; }
    public int getMaxHeight() { return maxHeight; }
    public String getBgColor() { return bgColor; }
    public String getBorderColor() { return borderColor; }
    public int getBorderWidth() { return borderWidth; }
    public int getBorderRadius() { return borderRadius; }
    public int[] getPadding() { return new int[] { paddingTop, paddingRight, paddingDown, paddingLeft }; }
}
