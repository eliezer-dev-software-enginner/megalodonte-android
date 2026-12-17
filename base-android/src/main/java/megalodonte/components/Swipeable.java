package megalodonte.components;

import java.util.List;
import java.util.Objects;
import megalodonte.base.components.Component;

/**
 * Lets the user drag any component sideways. The content follows the finger
 * and springs back on release; a drag longer than the threshold runs
 * {@link #onSwipeLeft(Runnable)} or {@link #onSwipeRight(Runnable)}.
 * Taps still reach the content, so a {@code Clickable} inside keeps working.
 *
 * <pre>{@code
 * new Swipeable(image)
 *     .onSwipeLeft(() -> page.set(page.get() + 1))
 *     .onSwipeRight(() -> page.set(page.get() - 1));
 * }</pre>
 */
public final class Swipeable extends Component {
    private final Component content;
    private Runnable onSwipeLeft;
    private Runnable onSwipeRight;
    private int thresholdDp = 48;

    public Swipeable(Component content) { this.content = Objects.requireNonNull(content); }

    /** Runs when the content is dragged to the left (to show the next item). */
    public Swipeable onSwipeLeft(Runnable action) { onSwipeLeft = action; return this; }

    /** Runs when the content is dragged to the right (to show the previous item). */
    public Swipeable onSwipeRight(Runnable action) { onSwipeRight = action; return this; }

    /** Minimum horizontal drag, in dp, that counts as a swipe. Default 48. */
    public Swipeable threshold(int dp) {
        if (dp <= 0) throw new IllegalArgumentException("Swipe threshold must be positive");
        thresholdDp = dp;
        return this;
    }

    public Component content() { return content; }
    public int thresholdDp() { return thresholdDp; }

    /** Called by the renderer; {@code toLeft} is the direction of the drag. */
    public void performSwipe(boolean toLeft) {
        Runnable action = toLeft ? onSwipeLeft : onSwipeRight;
        if (action != null) action.run();
    }

    @Override public List<Component> children() { return List.of(content); }
}
