package megalodonte.components;

import java.util.List;
import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.props.CardProps;

/** One-child surface with native elevation and theme-aware styling. */
public final class Card extends Component {
    private final Component content;
    private final CardProps props;
    /**
     * Creates a card with the theme's default surface, corner radius and elevation.
     *
     * @param content single child shown inside the card
     */
    public Card(Component content) { this(content, new CardProps()); }
    /**
     * Creates a card with custom styling. Without a fixed or fill size the
     * card wraps its content; sizes in the props are in dp.
     *
     * @param content single child shown inside the card
     * @param props   surface, border, elevation and size options
     */
    public Card(Component content, CardProps props) {
        this.content = Objects.requireNonNull(content);
        this.props = Objects.requireNonNull(props);
    }
    /**
     * Returns the card's child.
     *
     * @return the content given to the constructor
     */
    public Component content() { return content; }
    /**
     * Returns the styling options.
     *
     * @return the props given to the constructor
     */
    public CardProps props() { return props; }
    /**
     * Exposes the content so the runtime mounts and binds it.
     *
     * @return a single-element list with the content
     */
    @Override public List<Component> children() { return List.of(content); }
}
