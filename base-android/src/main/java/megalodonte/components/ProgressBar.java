package megalodonte.components;
import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;
/**
 * Horizontal determinate progress bar driven by an integer state from 0 to
 * 100 (percent). Values outside that range are clamped and {@code null} shows
 * 0, e.g. 150 shows a full bar. The bar is tinted with the theme's primary color.
 */
public final class ProgressBar extends Component {
    /** Progress in percent, 0 to 100. */
    public final State<Integer> state;
    /**
     * Creates a bar that follows {@code state}; changes update the mounted
     * bar without a new render and must happen on the UI thread.
     *
     * @param state progress in percent
     */
    public ProgressBar(State<Integer> state) { this.state = Objects.requireNonNull(state); }
}
