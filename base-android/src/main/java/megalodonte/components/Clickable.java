package megalodonte.components;

import java.util.List;
import java.util.Objects;
import megalodonte.base.components.Component;

/**
 * Makes any component tappable, with native touch feedback (ripple), focus
 * and the accessibility role of a button. Same API as the desktop Clickable:
 * {@code new Clickable(content).onClick(() -> ...)}.
 */
public final class Clickable extends Component
        implements megalodonte.contracts.ClickableContract<Component, Clickable> {
    private final Component content;
    private Runnable onClick;
    private boolean enabled = true;

    /**
     * Wraps {@code content}; without {@link #onClick(Runnable)} taps show the
     * ripple but do nothing. Layout content keeps its own fill width/height.
     *
     * @param content single component that becomes tappable
     */
    public Clickable(Component content) { this.content = Objects.requireNonNull(content); }

    /**
     * @deprecated pass {@code onClick} via the fluent {@link #onClick(Runnable)}
     * instead — {@code new Clickable(content).onClick(() -> ...)}.
     * @param content single component that becomes tappable
     * @param onClick tap callback; may be {@code null}
     */
    @Deprecated
    public Clickable(Component content, Runnable onClick) {
        this(content);
        this.onClick = onClick;
    }

    /** Fluent — chain after the constructor: {@code new Clickable(content).onClick(() -> ...)}.
     * @param onClick tap callback, replacing any previous one; {@code null} disables the action
     * @return this clickable, for chaining
     */
    @Override public Clickable onClick(Runnable onClick) { this.onClick = onClick; return this; }

    /**
     * Non-fluent variant of {@link #onClick(Runnable)}. The callback is read
     * on every tap, so it may be replaced after mounting.
     *
     * @param onClick tap callback; {@code null} disables the action
     */
    @Override public void setOnClick(Runnable onClick) { this.onClick = onClick; }

    /** Disabled clickables ignore taps; takes effect on the next tap, even after mounting.
     * <p>The native enabled state (and thus the ripple and focusability) is
     * applied only when the view is created, so a change after mounting stops
     * the callback but not the visual feedback until the next render.</p>
     * @param enabled {@code false} to ignore taps
     */
    @Override public void setEnabled(boolean enabled) { this.enabled = enabled; }

    /**
     * Returns the wrapped component.
     *
     * @return the content given to the constructor
     */
    @Override public Component content() { return content; }
    /**
     * Returns the tap callback.
     *
     * @return the callback, or {@code null} when none is set
     */
    @Override public Runnable getOnClick() { return onClick; }
    /**
     * Tells whether taps run the callback.
     *
     * @return {@code true} by default
     */
    @Override public boolean isEnabled() { return enabled; }
    /**
     * Exposes the content so the runtime mounts and binds it.
     *
     * @return a single-element list with the content
     */
    @Override public List<Component> children() { return List.of(content); }
}
