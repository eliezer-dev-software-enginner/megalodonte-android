package megalodonte.props;

/** Sizing and appearance for a native Android Card. */
public final class CardProps implements megalodonte.contracts.CardPropsContract<CardProps> {
    private boolean fillWidth, fillHeight;
    private int width = -2, height = -2, borderWidth, borderRadius;
    private String bgColor, borderColor;
    private String[] bgGradient;
    private int bgGradientAngle;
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
    /** Linear gradient from left to right; takes precedence over {@link #bgColor(String)}. */
    public CardProps bgGradient(String... colors) { return bgGradient(0, colors); }
    /**
     * Linear gradient whose colors run toward {@code angle} degrees, as in
     * Android's GradientDrawable: 0 = left to right, 90 = bottom to top,
     * 180 = right to left, 270 = top to bottom. Must be a multiple of 45.
     */
    public CardProps bgGradient(int angle, String... colors) {
        if (colors == null || colors.length < 2)
            throw new IllegalArgumentException("A gradient needs at least two colors");
        for (String color : colors) java.util.Objects.requireNonNull(color, "Gradient color");
        int normalized = ((angle % 360) + 360) % 360;
        if (normalized % 45 != 0) throw new IllegalArgumentException("Gradient angle must be a multiple of 45");
        bgGradient = colors.clone();
        bgGradientAngle = normalized;
        return this;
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
    public boolean hasBgGradient() { return bgGradient != null; }
    public String[] getBgGradient() { return bgGradient == null ? null : bgGradient.clone(); }
    public int getBgGradientAngle() { return bgGradientAngle; }
    public int[] getPadding() { return new int[] {paddingTop, paddingRight, paddingDown, paddingLeft}; }
}
