package megalodonte.components;

import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.props.ShapeProps;

/**
 * Decorative square (optionally with rounded corners). To place an icon on
 * it, layer both in a {@code Stack}: {@code new Stack().children(square, icon)}.
 */
public final class Square extends Component {
    private final int size;
    private final ShapeProps props;

    /**
     * Creates a square with the default shape fill.
     *
     * @param size side length in dp
     * @throws IllegalArgumentException when {@code size} is not positive
     */
    public Square(int size) { this(size, new ShapeProps()); }

    /** Creates a square with custom fill, border and corner radius. The view
     * is hidden from accessibility services because it is decorative.
     * @param size side length in dp
     * @param props fill, border, dash and corner options
     * @throws IllegalArgumentException when {@code size} is not positive
     */
    public Square(int size, ShapeProps props) {
        if (size <= 0) throw new IllegalArgumentException("Square size must be positive");
        this.size = size;
        this.props = Objects.requireNonNull(props);
    }

    /**
     * Returns the side length.
     *
     * @return positive side length in dp
     */
    public int size() { return size; }
    /**
     * Returns the fill and border options.
     *
     * @return the props given to the constructor
     */
    public ShapeProps props() { return props; }
}
