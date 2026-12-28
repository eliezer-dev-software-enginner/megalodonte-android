package megalodonte.components;

import java.util.List;
import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.base.state.ReadableState;

/**
 * Reloads its content when the user drags the screen down, like the Jetpack
 * Compose {@code PullToRefreshBox}. While the finger moves a spinner comes down
 * from the top; releasing past the threshold runs the callback. The spinner then
 * follows {@code refreshing}: set it to {@code true} in the callback and back to
 * {@code false} when the data arrives.
 *
 * <pre>{@code
 * private final State<Boolean> refreshing = State.of(false);
 *
 * new PullToRefresh(refreshing, this::reload,
 *     new Scroll(new Column().items(documents, this::card)));
 * }</pre>
 *
 * <p>It fills the space its parent gives and so does the content, so the drag
 * can start anywhere in the area. A {@code Scroll} at any depth of the content
 * scrolls first: the drag only counts when that scroll is at the top.</p>
 */
public final class PullToRefresh extends Component {
    private final ReadableState<Boolean> refreshing;
    private final Runnable onRefresh;
    private final Component content;

    /**
     * Wraps {@code content} in an area that can be pulled down.
     *
     * @param refreshing whether the spinner is shown; the caller changes it
     * @param onRefresh  callback run on the UI thread when the user releases the drag. If it
     *                   leaves {@code refreshing} false, the spinner goes away
     * @param content    component that is reloaded
     */
    public PullToRefresh(ReadableState<Boolean> refreshing, Runnable onRefresh, Component content) {
        this.refreshing = Objects.requireNonNull(refreshing, "refreshing");
        this.onRefresh = Objects.requireNonNull(onRefresh, "onRefresh");
        this.content = Objects.requireNonNull(content, "content");
    }

    /**
     * Returns the state that shows the spinner.
     *
     * @return the state given to the constructor
     */
    public ReadableState<Boolean> refreshing() { return refreshing; }

    /**
     * Returns the component that is reloaded.
     *
     * @return the content given to the constructor
     */
    public Component content() { return content; }

    /** Backend event entry point for a completed drag; runs the callback. */
    public void refresh() { onRefresh.run(); }

    /**
     * Returns the content as the only child.
     *
     * @return a one-element list
     */
    @Override public List<Component> children() { return List.of(content); }
}
