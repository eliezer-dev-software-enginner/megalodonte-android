package megalodonte.props;
/**
 * Layout options for a {@code Row}, a horizontal native {@code LinearLayout}.
 * Unlike the other layouts, a row fills its parent's width by default; call
 * {@link #hugWidth()} to make it wrap its content. Children that call
 * {@code fillWidth()} share the width left by their siblings (weight 1).
 */
public class RowProps extends LayoutProps<RowProps> implements megalodonte.contracts.RowPropsContract<RowProps> {
    /** Creates props that fill the parent's width (MATCH_PARENT), the row default. */
    public RowProps() { fillWidth(); }
    /**
     * Makes the row only as wide as its content, undoing the default fill.
     * Overridden only to satisfy {@code RowPropsContract}; the behavior is inherited.
     *
     * @return these props, for chaining
     */
    @Override public RowProps hugWidth() { return super.hugWidth(); }
    /**
     * Aligns the children to the start (left in LTR), the default; useful to undo
     * {@link #centerHorizontally()} or {@link #rightHorizontally()}.
     *
     * @return these props, for chaining
     */
    public RowProps leftHorizontally() { return horizontalAlignment(HorizontalAlignment.START); }
    /**
     * Pushes the children to the end of the row (right in LTR). Only visible
     * when the row is wider than its content, e.g. with the default fill width.
     *
     * @return these props, for chaining
     */
    public RowProps rightHorizontally() { return horizontalAlignment(HorizontalAlignment.END); }
    /**
     * Aligns the children to the bottom of the row; visible when the row is
     * taller than its shortest child.
     *
     * @return these props, for chaining
     */
    public RowProps bottomVertically() { return verticalAlignment(VerticalAlignment.BOTTOM); }
}
