package megalodonte.components;

import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;
import megalodonte.props.ImageProps;

/**
 * Native Android image loaded from a content URI, file URI or asset path.
 * <p>
 * Source resolution: {@code file:} URIs and absolute paths are decoded from
 * the file system; anything else is read from the app's assets and, when no
 * such asset exists or cannot be decoded, looked up as a drawable resource by
 * file name without extension. A blank source shows nothing. The description
 * becomes the view's {@code contentDescription}; the constructors without a
 * description pass an empty one, meant for decorative images. Sizes are in dp
 * (default 100 x 100) and the aspect ratio is preserved by default.
 * </p>
 */
public final class Image extends Component {
    /** Image location; a change reloads the mounted image. */
    public final State<String> source;
    /** Spoken description ({@code contentDescription}); empty for decorative images. */
    public final String description;
    /** Width in dp, rounded from the props. */
    public final int width;
    /** Height in dp, rounded from the props. */
    public final int height;
    /** Size and scaling options. */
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
     * @throws IllegalArgumentException when a dimension is not positive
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
     * @throws IllegalArgumentException when a dimension is not positive
     */
    public Image(String source, String description, int width, int height) {
        this(source, description, new ImageProps().width(width).height(height));
    }

    /** Creates an accessible image from a fixed path with custom properties.
     * @param source path relative to the app's assets directory
     * @param description spoken description of the image
     * @param props image size and scaling
     * @throws IllegalArgumentException when a dimension is not positive
     */
    public Image(String source, String description, ImageProps props) {
        this(State.of(Objects.requireNonNull(source, "source")), description, props);
    }

    /** Creates an image whose source follows a caller-owned state.
     * Changing the state reloads the mounted image without a new render; the
     * file is decoded on the UI thread, so prefer reasonably small images.
     * @param source mutable image path
     * @param description spoken description of the image
     * @param width width in dp
     * @param height height in dp
     * @throws IllegalArgumentException when a dimension is not positive
     */
    public Image(State<String> source, String description, int width, int height) {
        this(source, description, new ImageProps().width(width).height(height));
    }

    /** Creates an image whose source follows a caller-owned state and custom properties.
     * @param source mutable image path
     * @param description spoken description of the image
     * @param props image size and scaling; fractional dp sizes are rounded
     *              to the nearest integer, e.g. 47.5 becomes 48
     * @throws IllegalArgumentException when a dimension is not positive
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
