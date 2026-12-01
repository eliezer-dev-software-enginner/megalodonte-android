package megalodonte.components;

import java.util.Objects;
import megalodonte.base.components.Component;

/** Native icon backed by an Android drawable resource name. */
public final class ResourceIcon extends Component {
    private final String resource;
    private final String description;
    private final int size;
    private final String tint;

    public ResourceIcon(String resource, String description, int size) {
        this(resource, description, size, null);
    }

    public ResourceIcon(String resource, String description, int size, String tint) {
        if (resource == null || resource.isBlank()) throw new IllegalArgumentException("Icon resource must not be blank");
        if (description == null || description.isBlank()) throw new IllegalArgumentException("Icon description must not be blank");
        if (size <= 0) throw new IllegalArgumentException("Icon size must be positive");
        this.resource = resource;
        this.description = description;
        this.size = size;
        this.tint = tint;
    }

    public String resource() { return resource; }
    public String description() { return description; }
    public int size() { return size; }
    public String tint() { return tint; }
}
