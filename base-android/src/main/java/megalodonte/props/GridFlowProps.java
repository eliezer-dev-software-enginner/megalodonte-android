package megalodonte.props;

/** Fixed cell size, spacing and alignment for a wrapping grid. */
public final class GridFlowProps implements megalodonte.contracts.GridFlowPropsContract<GridFlowProps> {
    private double tileWidth = -1, tileHeight = -1, minWidth = -1;
    private int spacingVertical, spacingHorizontal;
    private boolean centerHorizontal;
    public GridFlowProps tileSize(double width, double height) {
        if (!(width > 0) || !(height > 0)) throw new IllegalArgumentException("Tile size must be positive");
        tileWidth = width; tileHeight = height; return this;
    }
    public GridFlowProps minWidth(double value) {
        if (!(value > 0)) throw new IllegalArgumentException("Minimum width must be positive");
        minWidth = value; return this;
    }
    public GridFlowProps spacingOf(int value) { return spacingVertical(value).spacingHorizontal(value); }
    public GridFlowProps spacingVertical(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative spacing");
        spacingVertical = value; return this;
    }
    public GridFlowProps spacingHorizontal(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative spacing");
        spacingHorizontal = value; return this;
    }
    public GridFlowProps centerHorizontally() { centerHorizontal = true; return this; }
    public double getTileWidth() { return tileWidth; }
    public double getTileHeight() { return tileHeight; }
    public double getMinWidth() { return minWidth; }
    public int getSpacingVertical() { return spacingVertical; }
    public int getSpacingHorizontal() { return spacingHorizontal; }
    public boolean isCenterHorizontal() { return centerHorizontal; }
}
