package megalodonte.props;

/** Theme-aware colors and dimensions for a native Android SimpleTable. */
public final class SimpleTableProps implements megalodonte.contracts.SimpleTablePropsContract<SimpleTableProps>, DashedBorder<SimpleTableProps> {
    private int borderDash, borderGap;
    @Override public SimpleTableProps borderDashed(int dash, int gap) { DashedBorder.requirePositive(dash, gap); borderDash = dash; borderGap = gap; return this; }
    @Override public boolean isBorderDashed() { return borderDash > 0; }
    @Override public int getBorderDash() { return borderDash; }
    @Override public int getBorderGap() { return borderGap; }
    private Double maxWidth, maxHeight;
    private String bgColor, headerBgColor, headerTextColor, borderColor;
    private String rowEvenColor, rowOddColor, rowHoverColor, selectionColor;
    private String focusColor, rowTextColor, separatorColor;
    private int borderWidth, borderRadius, headerHeight;
    private boolean striped = true;
    public SimpleTableProps maxWidth(double value) { maxWidth = positive(value); return this; }
    public SimpleTableProps maxHeight(double value) { maxHeight = positive(value); return this; }
    public SimpleTableProps bgColor(String value) { bgColor = value; return this; }
    public SimpleTableProps headerBgColor(String value) { headerBgColor = value; return this; }
    public SimpleTableProps headerTextColor(String value) { headerTextColor = value; return this; }
    public SimpleTableProps borderColor(String value) { borderColor = value; return this; }
    public SimpleTableProps borderWidth(int value) { borderWidth = nonnegative(value); return this; }
    public SimpleTableProps borderRadius(int value) { borderRadius = nonnegative(value); return this; }
    public SimpleTableProps striped(boolean value) { striped = value; return this; }
    public SimpleTableProps rowEvenColor(String value) { rowEvenColor = value; return this; }
    public SimpleTableProps rowOddColor(String value) { rowOddColor = value; return this; }
    public SimpleTableProps rowHoverColor(String value) { rowHoverColor = value; return this; }
    public SimpleTableProps selectionColor(String value) { selectionColor = value; return this; }
    public SimpleTableProps focusColor(String value) { focusColor = value; return this; }
    public SimpleTableProps rowTextColor(String value) { rowTextColor = value; return this; }
    public SimpleTableProps separatorColor(String value) { separatorColor = value; return this; }
    public SimpleTableProps headerHeight(int value) { headerHeight = positiveInt(value); return this; }
    private static double positive(double value) {
        if (!(value > 0)) throw new IllegalArgumentException("Table dimension must be positive"); return value;
    }
    private static int positiveInt(int value) {
        if (value <= 0) throw new IllegalArgumentException("Table dimension must be positive"); return value;
    }
    private static int nonnegative(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative table dimension"); return value;
    }
    public Double getMaxWidth() { return maxWidth; }
    public Double getMaxHeight() { return maxHeight; }
    public String getBgColor() { return bgColor; }
    public String getHeaderBgColor() { return headerBgColor; }
    public String getHeaderTextColor() { return headerTextColor; }
    public String getBorderColor() { return borderColor; }
    public int getBorderWidth() { return borderWidth; }
    public int getBorderRadius() { return borderRadius; }
    public boolean isStriped() { return striped; }
    public String getRowEvenColor() { return rowEvenColor; }
    public String getRowOddColor() { return rowOddColor; }
    public String getRowHoverColor() { return rowHoverColor; }
    public String getSelectionColor() { return selectionColor; }
    public String getFocusColor() { return focusColor; }
    public String getRowTextColor() { return rowTextColor; }
    public String getSeparatorColor() { return separatorColor; }
    public int getHeaderHeight() { return headerHeight; }
}
