package megalodonte.components;
import megalodonte.base.components.Component;
import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;
/**
 * Vertical gap between the children of a {@code Column}.
 * <p>
 * Three modes: a fixed height in dp (reactive when built from a state), a
 * flexible spacer that takes the remaining height (layout weight 1), or a
 * percentage. The percentage is applied as a layout weight, so it is
 * relative to the other weighted children of the column, not to the
 * column's full height: two {@code "50%"} spacers split the remaining space
 * in half, but a single {@code "50%"} spacer takes all of it.
 * </p>
 * <p>
 * In a {@code Row}, only a fixed size has an effect, as a minimum height.
 * Size changes after mounting are ignored for flexible spacers; negative
 * updates are clamped to 0.
 * </p>
 */
public final class SpacerVertical extends Component {
    /** Fixed height in dp; 0 for flexible and percentage spacers. */
    public final ReadableState<Integer> size;
    /** Percentage used as a layout weight, or {@code null} when not a percentage spacer. */
    public final Float percent;
    /** Whether the spacer takes the remaining height; read when the view is mounted. */
    public boolean flexible;
    /** Creates a flexible spacer that pushes the following children to the end of the column. */
    public SpacerVertical() { this(0); flexible = true; }
    /**
     * Creates a fixed spacer.
     *
     * @param size height in dp
     */
    public SpacerVertical(int size) { this(State.of(size)); }
    /** Creates a spacer whose height is a percentage of its parent.
     * @param percent percentage string such as {@code "80%"}; used as a layout
     *                weight, see the class description
     * @throws IllegalArgumentException when the text does not end with
     *                                  {@code %} or the number is negative
     * @throws NumberFormatException    when the number cannot be parsed
     */
    public SpacerVertical(String percent) {
        this.size = State.of(0);
        this.percent = parsePercent(percent);
        this.flexible = false;
    }
    /**
     * Creates a spacer whose height follows a state; changes resize the
     * mounted view without a new render and must happen on the UI thread.
     *
     * @param size height in dp
     */
    public SpacerVertical(ReadableState<Integer> size) { this.size = java.util.Objects.requireNonNull(size); this.percent = null; }
    /**
     * Makes the spacer flexible: it takes the remaining height and size
     * changes are ignored. Must be called before mounting.
     *
     * @return this spacer, for chaining
     */
    public SpacerVertical fill() { flexible = true; return this; }
    /**
     * Parses text such as {@code " 80 % "} into {@code 80.0f}; surrounding
     * spaces and decimals are accepted.
     *
     * @param percent text ending with {@code %}
     * @return the non-negative number before the {@code %}
     * @throws IllegalArgumentException when the text does not end with
     *                                  {@code %} or the number is negative
     * @throws NumberFormatException    when the number cannot be parsed
     */
    private static float parsePercent(String percent) {
        String value = java.util.Objects.requireNonNull(percent, "percent").trim();
        if (!value.endsWith("%")) throw new IllegalArgumentException("Percent must end with '%': " + percent);
        float parsed = Float.parseFloat(value.substring(0, value.length() - 1).trim());
        if (parsed < 0) throw new IllegalArgumentException("Percent must not be negative: " + percent);
        return parsed;
    }
}
