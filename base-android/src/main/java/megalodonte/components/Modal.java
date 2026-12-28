package megalodonte.components;

import java.util.List;
import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;

/**
 * Popup over the whole screen, with a darkened background, shown while a state
 * is {@code true}. A tap outside the content or the system Back writes
 * {@code false} to the state, so the caller only sets it to open or close.
 *
 * <pre>{@code
 * private final State<Boolean> confirming = State.of(false);
 *
 * new Column().children(
 *     new Button("Delete").onClick(() -> confirming.set(true)),
 *     new Modal(confirming, new Card(confirmation(), new CardProps().fillWidth())));
 * }</pre>
 *
 * <p>It can go anywhere in the screen tree and takes no space there. The
 * content is centered, up to 560 dp wide with 24 dp to the screen edges, and
 * draws its own surface: use a {@code Card}. It is mounted with the screen, not
 * on each opening, so its states are kept between openings. The popup closes
 * with the screen. Same constructor as the desktop {@code Modal}, without its
 * close button.</p>
 */
public final class Modal extends Component {
    private final State<Boolean> visible;
    private final Component content;

    /**
     * Creates a popup controlled by {@code visible}.
     *
     * @param visible whether the popup is shown; also written when the user dismisses it
     * @param content component shown in the popup
     */
    public Modal(State<Boolean> visible, Component content) {
        this.visible = Objects.requireNonNull(visible, "visible");
        this.content = Objects.requireNonNull(content, "content");
    }

    /**
     * Returns the state that controls the popup.
     *
     * @return the state given to the constructor
     */
    public State<Boolean> visible() { return visible; }

    /**
     * Returns the component shown in the popup.
     *
     * @return the content given to the constructor
     */
    public Component content() { return content; }

    /** Backend event entry point for a tap outside or the system Back; closes the popup. */
    public void dismiss() { visible.set(false); }

    /**
     * Returns the content as the only child.
     *
     * @return a one-element list
     */
    @Override public List<Component> children() { return List.of(content); }
}
