package megalodonte.components;

import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;
import megalodonte.props.ImageProps;

/** Native Android image loaded from a content URI, file URI or asset path. */
public final class Image extends Component {
    public final State<String> source;
    public final String description;
    public final int width;
    public final int height;
    public final ImageProps props;

    public Image(State<String> source, String description, int width, int height) {
        this(source, description, new ImageProps().width(width).height(height));
    }

    public Image(State<String> source, String description, ImageProps props) {
        this.source = Objects.requireNonNull(source);
        this.description = Objects.requireNonNull(description);
        this.props = Objects.requireNonNull(props);
        if (props.getWidth() <= 0 || props.getHeight() <= 0)
            throw new IllegalArgumentException("Image dimensions must be positive");
        this.width = (int) Math.round(props.getWidth());
        this.height = (int) Math.round(props.getHeight());
    }
}
