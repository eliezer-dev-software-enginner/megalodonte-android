package megalodonte.components;

import java.util.List;
import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.props.CardProps;

/** One-child surface with native elevation and theme-aware styling. */
public final class Card extends Component {
    private final Component content;
    private final CardProps props;
    public Card(Component content) { this(content, new CardProps()); }
    public Card(Component content, CardProps props) {
        this.content = Objects.requireNonNull(content);
        this.props = Objects.requireNonNull(props);
    }
    public Component content() { return content; }
    public CardProps props() { return props; }
    @Override public List<Component> children() { return List.of(content); }
}
