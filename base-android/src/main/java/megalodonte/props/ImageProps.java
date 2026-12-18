package megalodonte.props;

/**
 * Display size and scaling of an {@code Image}. Sizes are in dp and default to
 * 100 x 100. The setters do not validate; the {@code Image} constructor rejects
 * a width or height that is not positive and rounds both to whole dp.
 */
public class ImageProps implements megalodonte.contracts.ImagePropsContract<ImageProps> {
    private double width = 100;
    private double height = 100;
    private boolean preserveRatio = true;

    /**
     * Sets a square size.
     *
     * @param size width and height in dp; must be positive when the image is built
     * @return these props, for chaining
     */
    public ImageProps size(double size) { return width(size).height(size); }
    /**
     * Sets the view width.
     *
     * @param value width in dp; must be positive when the image is built
     * @return these props, for chaining
     */
    public ImageProps width(double value) { width = value; return this; }
    /**
     * Sets the view height.
     *
     * @param value height in dp; must be positive when the image is built
     * @return these props, for chaining
     */
    public ImageProps height(double value) { height = value; return this; }
    /**
     * Chooses how the picture fits the view. {@code true} (default) scales it
     * uniformly to fit inside the box, centered ({@code FIT_CENTER}, with
     * adjusted view bounds); {@code false} stretches it to fill the box
     * ({@code FIT_XY}), which may distort it.
     *
     * @param preserve whether to keep the picture's aspect ratio
     * @return these props, for chaining
     */
    public ImageProps preserveRatio(boolean preserve) { preserveRatio = preserve; return this; }
    /**
     * Returns the requested width.
     *
     * @return width in dp (default 100)
     */
    public double getWidth() { return width; }
    /**
     * Returns the requested height.
     *
     * @return height in dp (default 100)
     */
    public double getHeight() { return height; }
    /**
     * Tells whether the aspect ratio is kept.
     *
     * @return {@code true} to fit inside the box, {@code false} to stretch
     */
    public boolean isPreserveRatio() { return preserveRatio; }
}
