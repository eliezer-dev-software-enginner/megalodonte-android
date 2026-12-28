package megalodonte;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import megalodonte.base.components.Component;
import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;
/**
 * Conditional block: shows one content while the condition is {@code true}
 * and, optionally, another otherwise. A {@code null} condition value counts as
 * {@code false}.
 * <p>
 * Each branch is built the first time the condition selects it, so a supplier
 * may read values that only exist by then. After that the branch is kept: a
 * condition change only toggles visibility ({@code View.GONE}), so branch
 * fields and native state such as typed text survive the switch, and hidden
 * content takes no space. With no false branch, the whole block is hidden while
 * the condition is {@code false}.
 * </p>
 */
public final class Show extends Component implements megalodonte.contracts.ConditionalContent<Component> {
    /** Decides which branch is visible; observed by the runtime while mounted. */
    public final ReadableState<Boolean> condition;
    private final Supplier<Component> trueFactory;
    private final Supplier<Component> falseFactory;
    private Component trueContent;
    private Component falseContent;
    /**
     * Stores the suppliers and builds the branch selected now.
     *
     * @param condition drives which branch is visible
     * @param yes       builds the content for {@code true}
     * @param no        builds the content for {@code false}, or {@code null} for none
     */
    private Show(ReadableState<Boolean> condition, Supplier<Component> yes, Supplier<Component> no) {
        this.condition = Objects.requireNonNull(condition);
        this.trueFactory = Objects.requireNonNull(yes);
        this.falseFactory = no;
        buildActive();
    }
    /**
     * Runtime entry point: builds the branch selected by the current condition
     * if it does not exist yet.
     *
     * @return the branch built by this call, or {@code null} when there was nothing to build
     */
    public Component buildActive() {
        if (Boolean.TRUE.equals(condition.get())) {
            if (trueContent != null) return null;
            return trueContent = Objects.requireNonNull(trueFactory.get());
        }
        if (falseFactory == null || falseContent != null) return null;
        return falseContent = Objects.requireNonNull(falseFactory.get());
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
     * @return the true branch, or {@code null} while it was never needed
     */
    @Override public Component trueContent() { return trueContent; }
    /**
     * Returns the branch shown while the condition is {@code false}.
     *
     * @return the false branch, or empty when there is none or it was never needed
     */
    @Override public Optional<Component> falseContent() { return Optional.ofNullable(falseContent); }
    /**
     * Shows content only while {@code condition} is {@code true}.
     *
     * @param condition reactive condition
     * @param yes       builds the content; called once, the first time the condition is {@code true}
     * @return the conditional block
     */
    public static Show when(ReadableState<Boolean> condition, Supplier<Component> yes) { return new Show(condition, yes, null); }
    /**
     * Switches between two contents following {@code condition}.
     *
     * @param condition reactive condition
     * @param yes       builds the content for {@code true}; called once, when first needed
     * @param no        builds the content for {@code false}; called once, when first needed
     * @return the conditional block
     */
    public static Show when(ReadableState<Boolean> condition, Supplier<Component> yes, Supplier<Component> no) {
        return new Show(condition, yes, Objects.requireNonNull(no));
    }
    /**
     * Static variant decided at render time; it does not react to later
     * changes. When {@code condition} is {@code false} the supplier is never
     * called and the block stays hidden.
     *
     * @param condition value decided at render time
     * @param yes       builds the content; called only when {@code condition} is {@code true}
     * @return the conditional block
     */
    public static Show when(boolean condition, Supplier<Component> yes) { return when(State.of(condition), yes); }
    /**
     * Static variant decided at render time: only the selected supplier is called.
     *
     * @param condition value decided at render time
     * @param yes       builds the content for {@code true}
     * @param no        builds the content for {@code false}
     * @return the conditional block
     */
    public static Show when(boolean condition, Supplier<Component> yes, Supplier<Component> no) {
        return when(State.of(condition), yes, no);
    }
    /**
     * Returns the branches built so far (true first).
     *
     * @return a new list with zero, one or two branches
     */
    @Override public List<Component> children() {
        List<Component> built = new ArrayList<>(2);
        if (trueContent != null) built.add(trueContent);
        if (falseContent != null) built.add(falseContent);
        return List.copyOf(built);
    }
}
