package megalodonte.props;

public class ImageProps implements megalodonte.contracts.ImagePropsContract<ImageProps> {
    private double width = 100;
    private double height = 100;
    private boolean preserveRatio = true;

    public ImageProps size(double size) { return width(size).height(size); }
    public ImageProps width(double value) { width = value; return this; }
    public ImageProps height(double value) { height = value; return this; }
    public ImageProps preserveRatio(boolean preserve) { preserveRatio = preserve; return this; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public boolean isPreserveRatio() { return preserveRatio; }
}
