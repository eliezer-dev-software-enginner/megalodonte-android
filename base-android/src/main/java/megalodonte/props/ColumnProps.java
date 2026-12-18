package megalodonte.props;
/**
 * Layout options for a {@code Column}, a vertical native {@code LinearLayout}.
 * It adds nothing to {@link LayoutProps}: by default the column wraps its
 * content in both directions, aligns children to the top-start and has a
 * transparent background. Children that call {@code fillHeight()} share the
 * height left by their siblings (weight 1).
 */
public class ColumnProps extends LayoutProps<ColumnProps> implements megalodonte.contracts.ColumnPropsContract<ColumnProps> { }
