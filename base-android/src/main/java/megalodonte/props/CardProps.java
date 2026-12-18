package megalodonte.props;

/** Sizing and appearance for a native Android Card. */
public final class CardProps implements megalodonte.contracts.CardPropsContract<CardProps>,
        megalodonte.contracts.GradientBackgroundContract<CardProps> {
    private boolean fillWidth, fillHeight;
    private int width = -2, height = -2, borderWidth, borderRadius;
    private String bgColor, borderColor;
    private megalodonte.common_platform.LinearGradient bgGradient;
    private int elevation = 4;
    private int borderDash, borderGap;
    private int[] cornerRadii;
    private int paddingTop = -1, paddingRight = -1, paddingDown = -1, paddingLeft = -1;

    public CardProps fillWidth() { fillWidth = true; return this; }
    public CardProps fillHeight() { fillHeight = true; return this; }
    public CardProps width(int value) { width = positive(value); return this; }
    public CardProps width(double value) { return width((int) Math.round(value)); }
    public CardProps height(int value) { height = positive(value); return this; }
    public CardProps bgColor(String value) { bgColor = value; return this; }
    public CardProps borderColor(String value) { borderColor = value; return this; }
    public CardProps borderWidth(int value) { borderWidth = nonnegative(value); return this; }
    /** Draws the border dashed, 4dp dashes 4dp apart; turns the border on like {@link #borderColor(String)}. */
    public CardProps borderDashed() { return borderDashed(4, 4); }
    /** Draws the border dashed with the given dash and gap lengths in dp. */
    public CardProps borderDashed(int dash, int gap) { borderDash = positive(dash); borderGap = positive(gap); return this; }
    public boolean isBorderDashed() { return borderDash > 0; }
    public int getBorderDash() { return borderDash; }
    public int getBorderGap() { return borderGap; }
    /** Shadow depth in dp (default 4); 0 draws a flat card. */
    @Override public CardProps elevation(int value) { elevation = nonnegative(value); return this; }
    public int getElevation() { return elevation; }
    public CardProps borderRadius(int value) { borderRadius = nonnegative(value); cornerRadii = null; return this; }
    /**
     * Rounds each corner separately, in CSS order: top-left, top-right,
     * bottom-right, bottom-left. Zero keeps that corner square.
     */
    public CardProps borderRadius(int topLeft, int topRight, int bottomRight, int bottomLeft) {
        cornerRadii = new int[] {nonnegative(topLeft), nonnegative(topRight),
            nonnegative(bottomRight), nonnegative(bottomLeft)};
        return this;
    }
    /** Takes precedence over {@link #bgColor(String)}; see GradientBackgroundContract for shortcuts. */
    @Override public CardProps bgGradient(megalodonte.common_platform.LinearGradient gradient) {
        bgGradient = java.util.Objects.requireNonNull(gradient); return this;
    }
    public CardProps paddingAll(int value) {
        paddingTop = paddingRight = paddingDown = paddingLeft = nonnegative(value); return this;
    }
    public CardProps paddingTop(int value) { paddingTop = nonnegative(value); return this; }
    public CardProps paddingRight(int value) { paddingRight = nonnegative(value); return this; }
    public CardProps paddingDown(int value) { paddingDown = nonnegative(value); return this; }
    public CardProps paddingLeft(int value) { paddingLeft = nonnegative(value); return this; }
    private static int positive(int value) {
        if (value <= 0) throw new IllegalArgumentException("Card dimension must be positive"); return value;
    }
    private static int nonnegative(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative card dimension"); return value;
    }

    public boolean hasFillWidth() { return fillWidth; }
    public boolean hasFillHeight() { return fillHeight; }
    public boolean hasFixedWidth() { return width > 0 && !fillWidth; }
    public boolean hasFixedHeight() { return height > 0; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public String getBgColor() { return bgColor; }
    public String getBorderColor() { return borderColor; }
    public int getBorderWidth() { return borderWidth; }
    public int getBorderRadius() { return borderRadius; }
    public boolean hasCornerRadii() { return cornerRadii != null; }
    /** Per-corner radii (top-left, top-right, bottom-right, bottom-left) or null. */
    public int[] getCornerRadii() { return cornerRadii == null ? null : cornerRadii.clone(); }
    @Override public megalodonte.common_platform.LinearGradient getBgGradient() { return bgGradient; }
    public int[] getPadding() { return new int[] {paddingTop, paddingRight, paddingDown, paddingLeft}; }
}
