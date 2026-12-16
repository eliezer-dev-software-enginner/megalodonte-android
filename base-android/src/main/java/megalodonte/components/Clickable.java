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

    public Clickable(Component content) { this.content = Objects.requireNonNull(content); }

    /**
     * @deprecated pass {@code onClick} via the fluent {@link #onClick(Runnable)}
     * instead — {@code new Clickable(content).onClick(() -> ...)}.
     */
    @Deprecated
    public Clickable(Component content, Runnable onClick) {
        this(content);
        this.onClick = onClick;
    }

    /** Fluent — chain after the constructor: {@code new Clickable(content).onClick(() -> ...)}. */
    @Override public Clickable onClick(Runnable onClick) { this.onClick = onClick; return this; }

    @Override public void setOnClick(Runnable onClick) { this.onClick = onClick; }

    /** Disabled clickables ignore taps; takes effect on the next tap, even after mounting. */
    @Override public void setEnabled(boolean enabled) { this.enabled = enabled; }

    @Override public Component content() { return content; }
    @Override public Runnable getOnClick() { return onClick; }
    @Override public boolean isEnabled() { return enabled; }
    @Override public List<Component> children() { return List.of(content); }
}
