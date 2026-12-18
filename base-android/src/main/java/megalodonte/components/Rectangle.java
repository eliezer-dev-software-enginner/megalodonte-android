package megalodonte.components;

import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.props.ShapeProps;

/**
 * Decorative rectangle (optionally with rounded corners), such as a page
 * indicator or a divider. Same fill and border options as {@link Square}.
 */
public final class Rectangle extends Component {
    private final int width;
    private final int height;
    private final ShapeProps props;

    /**
     * Creates a rectangle with the default shape fill.
     *
     * @param width  width in dp
     * @param height height in dp
     * @throws IllegalArgumentException when a dimension is not positive
     */
    public Rectangle(int width, int height) { this(width, height, new ShapeProps()); }

    /**
     * Creates a rectangle with custom fill, border and corner radius. The view
     * is hidden from accessibility services because it is decorative.
     *
     * @param width  width in dp
     * @param height height in dp
     * @param props  fill, border, dash and corner options
     * @throws IllegalArgumentException when a dimension is not positive
     */
    public Rectangle(int width, int height, ShapeProps props) {
        if (width <= 0 || height <= 0) throw new IllegalArgumentException("Rectangle dimensions must be positive");
        this.width = width;
        this.height = height;
        this.props = Objects.requireNonNull(props);
    }

    /**
     * Returns the width.
     *
     * @return positive width in dp
     */
    public int width() { return width; }
    /**
     * Returns the height.
     *
     * @return positive height in dp
     */
    public int height() { return height; }
    /**
     * Returns the fill and border options.
     *
     * @return the props given to the constructor
     */
    public ShapeProps props() { return props; }
}
