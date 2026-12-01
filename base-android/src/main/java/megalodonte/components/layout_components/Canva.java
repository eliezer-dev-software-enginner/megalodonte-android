package megalodonte.components.layout_components;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.props.CanvaProps;

/** Free-positioned children, with coordinates in platform scale units. */
public final class Canva extends Component {
    public record Placement(Component component, double x, double y) { }
    private final CanvaProps props;
    private final List<Placement> placements = new ArrayList<>();
    public Canva() { this(new CanvaProps()); }
    public Canva(CanvaProps props) { this.props = Objects.requireNonNull(props); }
    public Canva child(Component component) { return child(component, 0, 0); }
    public Canva child(Component component, double x, double y) {
        placements.add(new Placement(Objects.requireNonNull(component), x, y));
        return this;
    }
    public Canva children(Component... components) {
        for (Component component : components) child(component);
        return this;
    }
    public CanvaProps props() { return props; }
    public List<Placement> placements() { return List.copyOf(placements); }
    @Override public List<Component> children() {
        return placements.stream().map(Placement::component).toList();
    }
}
