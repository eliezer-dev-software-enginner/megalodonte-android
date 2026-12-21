package megalodonte.v2;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import megalodonte.base.components.Component;
import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;
/**
 * Conditional block: shows {@code trueContent} while the condition is
 * {@code true} and the optional {@code falseContent} otherwise.
 * <p>
 * Both branches are built once, when {@code when(...)} is called, and both are
 * mounted. A condition change only toggles visibility ({@code View.GONE}), so
 * branch fields and native state such as typed text survive the switch, and
 * hidden content takes no space. With no false branch, the whole block is
 * hidden while the condition is {@code false}.
 * </p>
 */
public final class Show extends Component implements megalodonte.contracts.ConditionalContent<Component> {
    /** Decides which branch is visible; observed by the runtime while mounted. */
    public final ReadableState<Boolean> condition;
    private final List<Component> children;
    private final Component trueContent;
    private final Component falseContent;
    /**
     * Stores the branches; the factories decide which ones exist.
     *
     * @param condition drives which branch is visible
     * @param yes       content for {@code true}
     * @param no        content for {@code false}, or {@code null} for none
     */
    private Show(ReadableState<Boolean> condition, Component yes, Component no) {
        this.condition = Objects.requireNonNull(condition);
        this.trueContent = Objects.requireNonNull(yes);
        this.falseContent = no;
        children = no == null ? List.of(yes) : List.of(yes, no);
    }
    /**
     * Returns the observed condition.
     *
     * @return state the runtime observes to switch branches
     */
    @Override public ReadableState<Boolean> condition() { return condition; }
    /**
     * Returns the branch shown while the condition is {@code true}.
     *
     * @return the true branch
     */
    @Override public Component trueContent() { return trueContent; }
    /**
     * Returns the branch shown while the condition is {@code false}.
     *
     * @return the false branch, or empty when the block simply hides
     */
    @Override public java.util.Optional<Component> falseContent() { return java.util.Optional.ofNullable(falseContent); }
    /**
     * Shows content only while {@code condition} is {@code true}.
     *
     * @param condition reactive condition
     * @param yes       builds the content; called once, immediately
     * @return the conditional block
     */
    public static Show when(ReadableState<Boolean> condition, Supplier<Component> yes) { return new Show(condition, yes.get(), null); }
    /**
     * Switches between two contents following {@code condition}.
     *
     * @param condition reactive condition
     * @param yes       builds the content for {@code true}; called once, immediately
     * @param no        builds the content for {@code false}; called once, immediately
     * @return the conditional block
     */
    public static Show when(ReadableState<Boolean> condition, Supplier<Component> yes, Supplier<Component> no) { return new Show(condition, yes.get(), no.get()); }
    /**
     * Static variant evaluated once at render time; it does not react to
     * later changes. When {@code condition} is {@code false} the supplier is
     * not called and an empty, hidden {@code Container} takes its place.
     *
     * @param condition value decided at render time
     * @param yes       builds the content; called only when {@code condition} is {@code true}
     * @return the conditional block
     */
    public static Show when(boolean condition, Supplier<Component> yes) {
        return new Show(State.of(condition), condition ? yes.get() : new megalodonte.components.layout_components.Container(), null);
    }
    /**
     * Static variant evaluated once at render time: only the selected
     * supplier is called, and its content is mounted as an always-visible
     * branch (the condition is fixed to {@code true}).
     *
     * @param condition value decided at render time
     * @param yes       builds the content for {@code true}
     * @param no        builds the content for {@code false}
     * @return the conditional block
     */
    public static Show when(boolean condition, Supplier<Component> yes, Supplier<Component> no) {
        return new Show(State.of(true), condition ? yes.get() : no.get(), null);
    }
    /**
     * Returns both branches (true first), so both are mounted and bound.
     *
     * @return the true branch and, when present, the false branch
     */
    @Override public List<Component> children() { return children; }
}
