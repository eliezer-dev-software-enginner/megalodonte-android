package megalodonte.components;

import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.props.ShapeProps;

/**
 * Decorative circle. To place an icon on it, layer both in a {@code Stack}:
 * {@code new Stack().children(circle, icon)}.
 */
public final class Circle extends Component {
    private final int diameter;
    private final ShapeProps props;

    /**
     * Creates a circle with the default shape fill.
     *
     * @param diameter diameter in dp
     * @throws IllegalArgumentException when {@code diameter} is not positive
     */
    public Circle(int diameter) { this(diameter, new ShapeProps()); }

    /** Creates a circle with custom fill and border. The view is hidden from
     * accessibility services because it is decorative.
     * @param diameter diameter in dp
     * @param props fill, border and dash options
     * @throws IllegalArgumentException when {@code diameter} is not positive
     */
    public Circle(int diameter, ShapeProps props) {
        if (diameter <= 0) throw new IllegalArgumentException("Circle diameter must be positive");
        this.diameter = diameter;
        this.props = Objects.requireNonNull(props);
    }

    /**
     * Returns the diameter.
     *
     * @return positive diameter in dp
     */
    public int diameter() { return diameter; }
    /**
     * Returns the fill and border options.
     *
     * @return the props given to the constructor
     */
    public ShapeProps props() { return props; }
}
