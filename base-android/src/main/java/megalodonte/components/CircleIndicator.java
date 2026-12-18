package megalodonte.components;

import java.util.Objects;
import megalodonte.base.components.Component;

/** Decorative circular status marker rendered as a native Android view. */
public final class CircleIndicator extends Component {
    private final int diameter;
    private final String color;

    /** Creates a noninteractive status dot.
     * It is hidden from accessibility services, so convey the status in text too.
     * @param diameter diameter in dp
     * @param color CSS-style hexadecimal color
     * @throws IllegalArgumentException when {@code diameter} is not positive
     */
    public CircleIndicator(int diameter, String color) {
        if (diameter <= 0) throw new IllegalArgumentException("Indicator diameter must be positive");
        this.diameter = diameter;
        this.color = Objects.requireNonNull(color, "color");
    }

    /** Returns the diameter in dp.
     * @return positive diameter */
    public int diameter() { return diameter; }

    /** Returns the indicator color.
     * @return color string as given to the constructor */
    public String color() { return color; }
}
