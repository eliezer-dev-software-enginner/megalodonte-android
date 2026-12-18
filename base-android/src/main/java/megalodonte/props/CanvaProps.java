package megalodonte.props;

/** Appearance of an absolutely positioned native surface. */
public final class CanvaProps extends LayoutProps<CanvaProps> implements megalodonte.contracts.CanvaPropsContract<CanvaProps>, DashedBorder<CanvaProps> {
    private int borderDash, borderGap;
    @Override public CanvaProps borderDashed(int dash, int gap) { DashedBorder.requirePositive(dash, gap); borderDash = dash; borderGap = gap; return this; }
    @Override public boolean isBorderDashed() { return borderDash > 0; }
    @Override public int getBorderDash() { return borderDash; }
    @Override public int getBorderGap() { return borderGap; }
    private String borderColor;
    private int borderWidth, borderRadius;
    public CanvaProps borderColor(String value) { borderColor = value; return this; }
    public CanvaProps borderWidth(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative border width");
        borderWidth = value; return this;
    }
    public CanvaProps borderRadius(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative border radius");
        borderRadius = value; return this;
    }
    public String getBorderColor() { return borderColor; }
    public int getBorderWidth() { return borderWidth; }
    public int getBorderRadius() { return borderRadius; }
}
