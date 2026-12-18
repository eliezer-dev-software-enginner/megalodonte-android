package megalodonte.components;

import java.util.Objects;
import megalodonte.base.components.Component;

/**
 * Native icon backed by an Android drawable resource name.
 * <p>
 * The resource is a drawable name of the app ({@code "ic_add"} or
 * {@code "drawable/ic_add"}) or a platform drawable
 * ({@code "android:drawable/ic_menu_add"}). It is resolved when the view is
 * created; an unknown name fails the mount with
 * {@link IllegalArgumentException}.
 * </p>
 */
public final class ResourceIcon extends Component {
    private final String resource;
    private final String description;
    private final int size;
    private final String tint;

    /**
     * Creates an icon drawn with the drawable's own colors.
     *
     * @param resource    drawable name, see the class description
     * @param description spoken description ({@code contentDescription})
     * @param size        width and height in dp
     * @throws IllegalArgumentException when {@code resource} or
     *                                  {@code description} is blank, or
     *                                  {@code size} is not positive
     */
    public ResourceIcon(String resource, String description, int size) {
        this(resource, description, size, null);
    }

    /**
     * Creates an icon, optionally recolored.
     *
     * @param resource    drawable name, see the class description
     * @param description spoken description ({@code contentDescription});
     *                    required so the icon is never silent for screen readers
     * @param size        width and height in dp
     * @param tint        CSS-style color applied to the whole drawable, or
     *                    {@code null} to keep its colors (inside a button,
     *                    {@code null} means the button's text color)
     * @throws IllegalArgumentException when {@code resource} or
     *                                  {@code description} is blank, or
     *                                  {@code size} is not positive
     */
    public ResourceIcon(String resource, String description, int size, String tint) {
        if (resource == null || resource.isBlank()) throw new IllegalArgumentException("Icon resource must not be blank");
        if (description == null || description.isBlank()) throw new IllegalArgumentException("Icon description must not be blank");
        if (size <= 0) throw new IllegalArgumentException("Icon size must be positive");
        this.resource = resource;
        this.description = description;
        this.size = size;
        this.tint = tint;
    }

    /**
     * Returns the drawable name.
     *
     * @return the non-blank resource name
     */
    public String resource() { return resource; }
    /**
     * Returns the spoken description.
     *
     * @return the non-blank description
     */
    public String description() { return description; }
    /**
     * Returns the icon size.
     *
     * @return positive width and height in dp
     */
    public int size() { return size; }
    /**
     * Returns the tint color.
     *
     * @return the color, or {@code null} when no tint was given
     */
    public String tint() { return tint; }
}
