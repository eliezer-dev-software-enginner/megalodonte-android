package megalodonte.components.layout_components;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.props.FlowRowProps;

/** Children flow horizontally and wrap according to the native measured width. */
public final class FlowRow extends Component {
    private final FlowRowProps props;
    private final List<Component> children = new ArrayList<>();
    public FlowRow() { this(new FlowRowProps()); }
    public FlowRow(FlowRowProps props) { this.props = Objects.requireNonNull(props); }
    public FlowRow child(Component child) { children.add(Objects.requireNonNull(child)); return this; }
    public FlowRow r_child(Component child) { return child(child); }
    public FlowRow children(Component... values) { children.addAll(List.of(values)); return this; }
    public FlowRow items(List<? extends Component> values) { children.addAll(values); return this; }
    public FlowRowProps props() { return props; }
    @Override public List<Component> children() { return List.copyOf(children); }
}
