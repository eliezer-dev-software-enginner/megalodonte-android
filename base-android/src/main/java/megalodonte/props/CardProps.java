package megalodonte.props;

/** Sizing and appearance for a native Android Card. */
public final class CardProps implements megalodonte.contracts.CardPropsContract<CardProps> {
    private boolean fillWidth, fillHeight;
    private int width = -2, height = -2, borderWidth, borderRadius;
    private String bgColor, borderColor;
    private int paddingTop = -1, paddingRight = -1, paddingDown = -1, paddingLeft = -1;

    public CardProps fillWidth() { fillWidth = true; return this; }
    public CardProps fillHeight() { fillHeight = true; return this; }
    public CardProps width(int value) { width = positive(value); return this; }
    public CardProps width(double value) { return width((int) Math.round(value)); }
    public CardProps height(int value) { height = positive(value); return this; }
    public CardProps bgColor(String value) { bgColor = value; return this; }
    public CardProps borderColor(String value) { borderColor = value; return this; }
    public CardProps borderWidth(int value) { borderWidth = nonnegative(value); return this; }
    public CardProps borderRadius(int value) { borderRadius = nonnegative(value); return this; }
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
    public int[] getPadding() { return new int[] {paddingTop, paddingRight, paddingDown, paddingLeft}; }
}
