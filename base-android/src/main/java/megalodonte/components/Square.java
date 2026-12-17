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

    public Square(int size) { this(size, new ShapeProps()); }

    /** @param size side length in dp */
    public Square(int size, ShapeProps props) {
        if (size <= 0) throw new IllegalArgumentException("Square size must be positive");
        this.size = size;
        this.props = Objects.requireNonNull(props);
    }

    public int size() { return size; }
    public ShapeProps props() { return props; }
}
