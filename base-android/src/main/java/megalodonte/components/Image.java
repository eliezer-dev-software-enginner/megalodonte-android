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

    /** Creates a decorative image from an asset path with the default size.
     * @param source path relative to the app's assets directory
     */
    public Image(String source) {
        this(source, "", new ImageProps());
    }

    /** Creates a decorative image from an asset path with custom sizing.
     * @param source path relative to the app's assets directory
     * @param props image size and scaling
     */
    public Image(String source, ImageProps props) {
        this(source, "", props);
    }

    /** Creates an accessible image from a fixed path with the default size.
     * @param source path relative to the app's assets directory
     * @param description spoken description of the image
     */
    public Image(String source, String description) {
        this(source, description, new ImageProps());
    }

    /** Creates an accessible image from a fixed path with explicit dimensions.
     * @param source path relative to the app's assets directory
     * @param description spoken description of the image
     * @param width width in dp
     * @param height height in dp
     */
    public Image(String source, String description, int width, int height) {
        this(source, description, new ImageProps().width(width).height(height));
    }

    /** Creates an accessible image from a fixed path with custom properties.
     * @param source path relative to the app's assets directory
     * @param description spoken description of the image
     * @param props image size and scaling
     */
    public Image(String source, String description, ImageProps props) {
        this(State.of(Objects.requireNonNull(source, "source")), description, props);
    }

    /** Creates an image whose source follows a caller-owned state.
     * @param source mutable image path
     * @param description spoken description of the image
     * @param width width in dp
     * @param height height in dp
     */
    public Image(State<String> source, String description, int width, int height) {
        this(source, description, new ImageProps().width(width).height(height));
    }

    /** Creates an image whose source follows a caller-owned state and custom properties.
     * @param source mutable image path
     * @param description spoken description of the image
     * @param props image size and scaling
     */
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
