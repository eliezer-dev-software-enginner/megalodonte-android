package megalodonte.base.components;

/**
 * Mutable holder for a component instance, analogous to React's {@code useRef}.
 * <p>
 * Bind it with {@link Component#ref(Ref)} to read the component created during
 * {@code render()} from the screen or from a view model. On Android the holder
 * exposes the declarative component only; the native view stays owned by the
 * bridge, so this is not a way to reach {@code android.view.View}.
 * </p>
 *
 * @param <T> the component type held by this reference
 */
public class Ref<T> implements megalodonte.contracts.RefContract<T> {
    private T current;

    /** Creates an empty reference; {@link #current()} returns {@code null} until bound. */
    public Ref() {
    }

    /**
     * Creates a reference with an initial value, replaced when a component is bound.
     *
     * @param initial value returned by {@link #current()} before binding; may be {@code null}
     */
    public Ref(T initial) {
        this.current = initial;
    }

    /**
     * Returns the held value.
     *
     * @return the component bound last, the initial value, or {@code null}
     */
    @Override
    public T current() {
        return current;
    }

    /**
     * Replaces the held value; called by {@link Component#ref(Ref)}. Each
     * render binds the newly created component, so after a re-render the
     * reference points to the new instance.
     *
     * @param component new value; may be {@code null}
     */
    @Override
    public void setCurrent(T component) {
        this.current = component;
    }
}
