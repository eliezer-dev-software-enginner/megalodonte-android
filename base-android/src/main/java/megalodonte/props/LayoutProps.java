package megalodonte.props;

public class LayoutProps<T extends LayoutProps<T>> implements megalodonte.contracts.LayoutPropsContract<T> {
    public enum HorizontalAlignment { START, CENTER, END }
    public enum VerticalAlignment { TOP, CENTER, BOTTOM }
    private int padding, spacing;
    private double width = -2, height = -2;
    private double minWidth = -1, maxWidth = -1, maxHeight = -1;
    private HorizontalAlignment horizontalAlignment = HorizontalAlignment.START;
    private VerticalAlignment verticalAlignment = VerticalAlignment.TOP;
    private String bgColor;
    private Runnable onClick;
    @SuppressWarnings("unchecked") protected T self() { return (T) this; }
    public T paddingAll(int value) { if (value < 0) throw new IllegalArgumentException("Negative padding"); padding = value; return self(); }
    public T spacingOf(int value) { if (value < 0) throw new IllegalArgumentException("Negative spacing"); spacing = value; return self(); }
    public T width(double value) { if (value < 0) throw new IllegalArgumentException("Negative width"); width = value; return self(); }
    public T height(double value) { if (value < 0) throw new IllegalArgumentException("Negative height"); height = value; return self(); }
    public T minWidth(double value) { if (value < 0) throw new IllegalArgumentException("Negative minimum width"); minWidth = value; return self(); }
    public T maxWidth(double value) { if (value < 0) throw new IllegalArgumentException("Negative maximum width"); maxWidth = value; return self(); }
    public T maxHeight(double value) { if (value < 0) throw new IllegalArgumentException("Negative maximum height"); maxHeight = value; return self(); }
    public T fillWidth() { width = -1; return self(); }
    public T hugWidth() { width = -2; return self(); }
    public T fillHeight() { height = -1; return self(); }
    public T centerHorizontally() { horizontalAlignment = HorizontalAlignment.CENTER; return self(); }
    public T centerVertically() { verticalAlignment = VerticalAlignment.CENTER; return self(); }
    protected T horizontalAlignment(HorizontalAlignment value) { horizontalAlignment = value; return self(); }
    protected T verticalAlignment(VerticalAlignment value) { verticalAlignment = value; return self(); }
    public T bgColor(String value) { bgColor = value; return self(); }
    public T onClick(Runnable callback) { onClick = callback; return self(); }
    public Runnable getOnClick() { return onClick; }
    public int getPadding() { return padding; }
    public int getSpacing() { return spacing; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public double getMinWidth() { return minWidth; }
    public double getMaxWidth() { return maxWidth; }
    public double getMaxHeight() { return maxHeight; }
    public boolean isCenterHorizontal() { return horizontalAlignment == HorizontalAlignment.CENTER; }
    public boolean isCenterVertical() { return verticalAlignment == VerticalAlignment.CENTER; }
    public HorizontalAlignment getHorizontalAlignment() { return horizontalAlignment; }
    public VerticalAlignment getVerticalAlignment() { return verticalAlignment; }
    public String getBgColor() { return bgColor; }
}
