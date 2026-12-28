package megalodonte.components;

import java.util.List;
import java.util.Objects;
import megalodonte.base.components.Component;

/**
 * Lets the user drag any component sideways. The content follows the finger
 * with growing resistance, so it never leaves its place, and springs back on
 * release; a drag longer than the threshold runs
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

    /**
     * Wraps {@code content}; without callbacks a drag only moves it and
     * springs back. Layout content keeps its own fill width/height.
     *
     * @param content single component that can be dragged
     */
    public Swipeable(Component content) { this.content = Objects.requireNonNull(content); }

    /** Runs when the content is dragged to the left (to show the next item).
     * @param action callback run on the UI thread on release; {@code null} for none
     * @return this swipeable, for chaining
     */
    public Swipeable onSwipeLeft(Runnable action) { onSwipeLeft = action; return this; }

    /** Runs when the content is dragged to the right (to show the previous item).
     * @param action callback run on the UI thread on release; {@code null} for none
     * @return this swipeable, for chaining
     */
    public Swipeable onSwipeRight(Runnable action) { onSwipeRight = action; return this; }

    /** Minimum horizontal drag, in dp, that counts as a swipe. Default 48.
     * The renderer converts it to pixels (48 dp is 144 px on a 3x screen). A
     * drag also has to be mostly horizontal to start; vertical movement is
     * left to a parent {@code Scroll}.
     * @param dp threshold in dp
     * @return this swipeable, for chaining
     * @throws IllegalArgumentException when {@code dp} is not positive
     */
    public Swipeable threshold(int dp) {
        if (dp <= 0) throw new IllegalArgumentException("Swipe threshold must be positive");
        thresholdDp = dp;
        return this;
    }

    /**
     * Returns the draggable component.
     *
     * @return the content given to the constructor
     */
    public Component content() { return content; }
    /**
     * Returns the swipe threshold.
     *
     * @return minimum drag distance in dp
     */
    public int thresholdDp() { return thresholdDp; }

    /**
     * How far the content moves for a drag. It starts close to the finger and
     * slows down, always staying under one and a half times the threshold, so a
     * long drag does not take the content off the screen.
     *
     * @param distance  horizontal drag; negative to the left
     * @param threshold swipe threshold, in the same unit as {@code distance}
     * @return displacement of the content, in the same unit and direction
     */
    public static float dragOffset(float distance, float threshold) {
        float limit = threshold * 1.5f;
        return limit * distance / (limit + Math.abs(distance));
    }

    /** Called by the renderer; {@code toLeft} is the direction of the drag.
     * Runs the matching callback, if any, after a release beyond the threshold.
     * @param toLeft {@code true} for a drag to the left
     */
    public void performSwipe(boolean toLeft) {
        Runnable action = toLeft ? onSwipeLeft : onSwipeRight;
        if (action != null) action.run();
    }

    /**
     * Exposes the content so the runtime mounts and binds it.
     *
     * @return a single-element list with the content
     */
    @Override public List<Component> children() { return List.of(content); }
}
