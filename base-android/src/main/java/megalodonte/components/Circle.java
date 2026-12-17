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

    public Circle(int diameter) { this(diameter, new ShapeProps()); }

    /** @param diameter diameter in dp */
    public Circle(int diameter, ShapeProps props) {
        if (diameter <= 0) throw new IllegalArgumentException("Circle diameter must be positive");
        this.diameter = diameter;
        this.props = Objects.requireNonNull(props);
    }

    public int diameter() { return diameter; }
    public ShapeProps props() { return props; }
}
