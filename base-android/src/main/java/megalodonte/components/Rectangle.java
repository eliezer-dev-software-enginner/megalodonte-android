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

    public Rectangle(int width, int height) { this(width, height, new ShapeProps()); }

    /**
     * @param width  width in dp
     * @param height height in dp
     */
    public Rectangle(int width, int height, ShapeProps props) {
        if (width <= 0 || height <= 0) throw new IllegalArgumentException("Rectangle dimensions must be positive");
        this.width = width;
        this.height = height;
        this.props = Objects.requireNonNull(props);
    }

    public int width() { return width; }
    public int height() { return height; }
    public ShapeProps props() { return props; }
}
