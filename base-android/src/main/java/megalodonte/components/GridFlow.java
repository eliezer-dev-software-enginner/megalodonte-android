package megalodonte.components;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import megalodonte.props.GridFlowProps;

/** Fixed-size native grid that wraps cells according to available width. */
public final class GridFlow extends megalodonte.base.components.Component {
    private final GridFlowProps props;
    private final List<megalodonte.base.components.Component> children = new ArrayList<>();
    public GridFlow() { this(new GridFlowProps()); }
    public GridFlow(GridFlowProps props) { this.props = Objects.requireNonNull(props); }
    public GridFlow child(megalodonte.base.components.Component child) {
        children.add(Objects.requireNonNull(child)); return this;
    }
    public <T> GridFlow items(Iterable<T> items, java.util.function.Function<T, ? extends megalodonte.base.components.Component> renderer) {
        for (T item : items) child(renderer.apply(item));
        return this;
    }
    public GridFlowProps props() { return props; }
    @Override public List<megalodonte.base.components.Component> children() { return List.copyOf(children); }
}
