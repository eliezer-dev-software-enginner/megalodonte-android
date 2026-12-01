package megalodonte.components;

import java.util.Objects;
import java.util.function.Consumer;

import megalodonte.base.components.Component;
import megalodonte.props.ButtonProps;

public final class Button extends Component {
    private final String label;
    private final ButtonProps props;
    private Runnable onClick = () -> {};
    private ResourceIcon icon;
    private String accessibleLabel;
    public Button(String label) { this(label, new ButtonProps()); }
    public Button(String label, ButtonProps props) {
        this.label = Objects.requireNonNull(label);
        this.props = Objects.requireNonNull(props);
    }
    public Button onClick(Runnable action) { onClick = Objects.requireNonNull(action); return this; }
    public Button onClick(Consumer<Button> action) {
        Objects.requireNonNull(action);
        return onClick(() -> action.accept(this));
    }
    public Button icon(ResourceIcon value) { icon = Objects.requireNonNull(value); return this; }
    public ResourceIcon icon() { return icon; }
    public Button accessibleLabel(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Button accessible label must not be blank");
        }
        accessibleLabel = value;
        return this;
    }
    public String accessibleLabel() { return accessibleLabel; }
    public String label() { return label; }
    public ButtonProps props() { return props; }
    /** Backend event entry point; client code declares callbacks through onClick. */
    public void dispatchClick() { onClick.run(); }
}
