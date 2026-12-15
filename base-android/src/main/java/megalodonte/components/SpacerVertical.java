package megalodonte.components;
import megalodonte.base.components.Component;
import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;
public final class SpacerVertical extends Component {
    public final ReadableState<Integer> size;
    public final Float percent;
    public boolean flexible;
    public SpacerVertical() { this(0); flexible = true; }
    public SpacerVertical(int size) { this(State.of(size)); }
    /** Creates a spacer whose height is a percentage of its parent.
     * @param percent percentage string such as {@code "80%"}
     */
    public SpacerVertical(String percent) {
        this.size = State.of(0);
        this.percent = parsePercent(percent);
        this.flexible = false;
    }
    public SpacerVertical(ReadableState<Integer> size) { this.size = java.util.Objects.requireNonNull(size); this.percent = null; }
    public SpacerVertical fill() { flexible = true; return this; }
    private static float parsePercent(String percent) {
        String value = java.util.Objects.requireNonNull(percent, "percent").trim();
        if (!value.endsWith("%")) throw new IllegalArgumentException("Percent must end with '%': " + percent);
        float parsed = Float.parseFloat(value.substring(0, value.length() - 1).trim());
        if (parsed < 0) throw new IllegalArgumentException("Percent must not be negative: " + percent);
        return parsed;
    }
}
