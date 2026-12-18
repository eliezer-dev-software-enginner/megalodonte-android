package megalodonte.props;

/**
 * Common sizing, padding, spacing, alignment, background and click options for
 * the Android layout components ({@code Column}, {@code Row}, {@code Container},
 * {@code Canva} and {@code FlowRow}).
 * <p>
 * The type parameter is the concrete props class ({@code ColumnProps},
 * {@code RowProps}, ...). Every fluent setter returns it through {@link #self()},
 * so a chain such as {@code new RowProps().paddingAll(8).rightHorizontally()}
 * keeps the subclass-specific methods available after a shared setter.
 * <p>
 * All lengths are in dp; the Android renderer converts them with the display
 * density. Width and height also accept two sentinels that map directly to the
 * Android {@code LayoutParams} constants: {@code -1} fills the parent
 * ({@code MATCH_PARENT}) and {@code -2} wraps the content ({@code WRAP_CONTENT},
 * the default). For the optional limits {@code minWidth}, {@code maxWidth} and
 * {@code maxHeight}, {@code -1} means "not set".
 *
 * @param <T> the concrete props type returned by the fluent setters
 */
public class LayoutProps<T extends LayoutProps<T>> implements megalodonte.contracts.LayoutPropsContract<T> {
    /**
     * Horizontal placement of the children inside the layout: {@code START}
     * (left in LTR, the default), {@code CENTER} or {@code END}, mapped to the
     * Android gravities START, CENTER_HORIZONTAL and END.
     */
    public enum HorizontalAlignment { START, CENTER, END }
    /**
     * Vertical placement of the children inside the layout: {@code TOP} (the
     * default), {@code CENTER} or {@code BOTTOM}, mapped to the Android
     * gravities TOP, CENTER_VERTICAL and BOTTOM.
     */
    public enum VerticalAlignment { TOP, CENTER, BOTTOM }
    private int padding, spacing;
    // -2 = WRAP_CONTENT (default), -1 = MATCH_PARENT; any other value is a size in dp.
    private double width = -2, height = -2;
    // -1 = no limit; the renderer only applies these when they are >= 0.
    private double minWidth = -1, maxWidth = -1, maxHeight = -1;
    private HorizontalAlignment horizontalAlignment = HorizontalAlignment.START;
    private VerticalAlignment verticalAlignment = VerticalAlignment.TOP;
    private String bgColor;
    private Runnable onClick;
    /**
     * Returns this instance typed as the concrete props class, so the shared
     * setters can return the subclass without each subclass overriding them.
     * The unchecked cast is safe because subclasses declare themselves as
     * {@code T} ({@code class RowProps extends LayoutProps<RowProps>}).
     *
     * @return this object as {@code T}
     */
    @SuppressWarnings("unchecked") protected T self() { return (T) this; }
    /**
     * Sets the base padding in dp used by every side that has no explicit
     * per-side value. A per-side setter wins regardless of call order: after
     * {@code paddingTop(4).paddingAll(16)} the top padding is still 4.
     *
     * @param value padding in dp for the sides not set individually; zero or more
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public T paddingAll(int value) { if (value < 0) throw new IllegalArgumentException("Negative padding"); padding = value; return self(); }
    // Por lado, como o Paddable do desktop; o lado não definido usa o paddingAll.
    // -1 = side not set (a real padding is never negative).
    private int paddingTop = -1, paddingRight = -1, paddingDown = -1, paddingLeft = -1;
    /**
     * Overrides the top padding, taking precedence over {@link #paddingAll(int)}.
     *
     * @param value top padding in dp; zero or more
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public T paddingTop(int value) { paddingTop = nonnegativePadding(value); return self(); }
    /**
     * Overrides the right padding, taking precedence over {@link #paddingAll(int)}.
     *
     * @param value right padding in dp; zero or more
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public T paddingRight(int value) { paddingRight = nonnegativePadding(value); return self(); }
    /**
     * Overrides the bottom padding ("down", as in the desktop API), taking
     * precedence over {@link #paddingAll(int)}.
     *
     * @param value bottom padding in dp; zero or more
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public T paddingDown(int value) { paddingDown = nonnegativePadding(value); return self(); }
    /**
     * Overrides the left padding, taking precedence over {@link #paddingAll(int)}.
     *
     * @param value left padding in dp; zero or more
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public T paddingLeft(int value) { paddingLeft = nonnegativePadding(value); return self(); }
    /**
     * Resolved padding per side: each side uses its own value when set and
     * falls back to {@link #paddingAll(int)} otherwise. This is what the
     * Android renderer applies; note the order differs from Android's
     * {@code setPadding(left, top, right, bottom)}.
     *
     * @return a new array of four dp values: top, right, down (bottom), left
     */
    public int[] getPaddingSides() {
        return new int[] {paddingTop < 0 ? padding : paddingTop, paddingRight < 0 ? padding : paddingRight,
            paddingDown < 0 ? padding : paddingDown, paddingLeft < 0 ? padding : paddingLeft};
    }
    /**
     * Validates a per-side padding before it replaces the {@code -1} "unset" sentinel.
     *
     * @param value requested padding in dp
     * @return {@code value} unchanged
     * @throws IllegalArgumentException if {@code value} is negative
     */
    private static int nonnegativePadding(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative padding");
        return value;
    }
    /**
     * Sets the gap in dp between consecutive children. The renderer applies it
     * as a start margin in a {@code Row} or a top margin in a {@code Column}/{@code Container};
     * the first child gets no margin. In a {@code FlowRow} it is the horizontal gap
     * (and the vertical one unless {@code verticalSpacing} is set).
     *
     * @param value gap in dp; zero or more (default 0)
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public T spacingOf(int value) { if (value < 0) throw new IllegalArgumentException("Negative spacing"); spacing = value; return self(); }
    /**
     * Sets a fixed width in dp, replacing the fill/wrap sentinels.
     *
     * @param value width in dp; zero or more (zero renders a zero-width view)
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative; use {@link #fillWidth()} or
     *         {@link #hugWidth()} for the sentinel sizes
     */
    public T width(double value) { if (value < 0) throw new IllegalArgumentException("Negative width"); width = value; return self(); }
    /**
     * Sets a fixed height in dp, replacing the fill/wrap sentinels.
     *
     * @param value height in dp; zero or more
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative; use {@link #fillHeight()} for the fill sentinel
     */
    public T height(double value) { if (value < 0) throw new IllegalArgumentException("Negative height"); height = value; return self(); }
    /**
     * Sets the minimum width in dp the native layout may shrink to.
     *
     * @param value minimum width in dp; zero or more (unset by default)
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public T minWidth(double value) { if (value < 0) throw new IllegalArgumentException("Negative minimum width"); minWidth = value; return self(); }
    /**
     * Caps the measured width in dp. The cap also applies when the layout fills
     * its parent: the native measure spec is turned into "at most" this value,
     * so the layout never exceeds it on a wide screen.
     *
     * @param value maximum width in dp; zero or more (unset by default)
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public T maxWidth(double value) { if (value < 0) throw new IllegalArgumentException("Negative maximum width"); maxWidth = value; return self(); }
    /**
     * Caps the measured height in dp, also when the layout fills its parent.
     *
     * @param value maximum height in dp; zero or more (unset by default)
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public T maxHeight(double value) { if (value < 0) throw new IllegalArgumentException("Negative maximum height"); maxHeight = value; return self(); }
    /**
     * Makes the layout as wide as its parent (sentinel {@code -1}, MATCH_PARENT).
     * Inside a {@code Row} the renderer turns it into weight 1 with zero width,
     * so several filling children share the remaining space equally.
     *
     * @return these props, for chaining
     */
    public T fillWidth() { width = -1; return self(); }
    /**
     * Makes the layout only as wide as its content (sentinel {@code -2},
     * WRAP_CONTENT), undoing {@link #fillWidth()} or a fixed width.
     *
     * @return these props, for chaining
     */
    public T hugWidth() { width = -2; return self(); }
    /**
     * Makes the layout as tall as its parent (sentinel {@code -1}, MATCH_PARENT).
     * Inside a {@code Column} or {@code Container} the renderer turns it into
     * weight 1 with zero height, so it takes the vertical space left by its siblings.
     *
     * @return these props, for chaining
     */
    public T fillHeight() { height = -1; return self(); }
    /**
     * Centers the children horizontally inside the layout (default: start).
     *
     * @return these props, for chaining
     */
    public T centerHorizontally() { horizontalAlignment = HorizontalAlignment.CENTER; return self(); }
    /**
     * Centers the children vertically inside the layout (default: top).
     *
     * @return these props, for chaining
     */
    public T centerVertically() { verticalAlignment = VerticalAlignment.CENTER; return self(); }
    /**
     * Sets any horizontal alignment; subclasses expose it through named
     * methods such as {@code RowProps.rightHorizontally()}.
     *
     * @param value new horizontal alignment of the children
     * @return these props, for chaining
     */
    protected T horizontalAlignment(HorizontalAlignment value) { horizontalAlignment = value; return self(); }
    /**
     * Sets any vertical alignment; subclasses expose it through named methods
     * such as {@code RowProps.bottomVertically()}.
     *
     * @param value new vertical alignment of the children
     * @return these props, for chaining
     */
    protected T verticalAlignment(VerticalAlignment value) { verticalAlignment = value; return self(); }
    /**
     * Sets the background color as a CSS color string (parsed by the shared
     * color rules, e.g. {@code "#1E88E5"}). When it stays {@code null},
     * {@code Column}, {@code Row} and {@code Container} are transparent, while
     * {@code Canva} and {@code FlowRow} paint the theme background color.
     *
     * @param value CSS color, or {@code null} for the default described above
     * @return these props, for chaining
     */
    public T bgColor(String value) { bgColor = value; return self(); }
    /**
     * Registers a click listener on the whole native layout. The callback runs
     * on the Android UI thread; a later call replaces the previous callback.
     *
     * @param callback action to run on click, or {@code null} for no listener
     * @return these props, for chaining
     */
    public T onClick(Runnable callback) { onClick = callback; return self(); }
    /**
     * Returns the click callback read by the renderer when the view is created.
     *
     * @return the callback, or {@code null} when the layout is not clickable
     */
    public Runnable getOnClick() { return onClick; }
    /**
     * Returns only the base padding set by {@link #paddingAll(int)}; per-side
     * values are ignored here. The renderer uses {@link #getPaddingSides()}.
     *
     * @return base padding in dp (default 0)
     */
    public int getPadding() { return padding; }
    /**
     * Returns the gap between children.
     *
     * @return spacing in dp (default 0)
     */
    public int getSpacing() { return spacing; }
    /**
     * Returns the requested width.
     *
     * @return width in dp, or {@code -1} (fill parent) / {@code -2} (wrap content, default)
     */
    public double getWidth() { return width; }
    /**
     * Returns the requested height.
     *
     * @return height in dp, or {@code -1} (fill parent) / {@code -2} (wrap content, default)
     */
    public double getHeight() { return height; }
    /**
     * Returns the minimum width.
     *
     * @return minimum width in dp, or {@code -1} when unset
     */
    public double getMinWidth() { return minWidth; }
    /**
     * Returns the maximum width.
     *
     * @return maximum width in dp, or {@code -1} when unset
     */
    public double getMaxWidth() { return maxWidth; }
    /**
     * Returns the maximum height.
     *
     * @return maximum height in dp, or {@code -1} when unset
     */
    public double getMaxHeight() { return maxHeight; }
    /**
     * Tells whether the children are centered horizontally.
     *
     * @return {@code true} only for {@link HorizontalAlignment#CENTER}
     */
    public boolean isCenterHorizontal() { return horizontalAlignment == HorizontalAlignment.CENTER; }
    /**
     * Tells whether the children are centered vertically.
     *
     * @return {@code true} only for {@link VerticalAlignment#CENTER}
     */
    public boolean isCenterVertical() { return verticalAlignment == VerticalAlignment.CENTER; }
    /**
     * Returns the horizontal alignment mapped to the native gravity.
     *
     * @return the alignment, {@link HorizontalAlignment#START} by default
     */
    public HorizontalAlignment getHorizontalAlignment() { return horizontalAlignment; }
    /**
     * Returns the vertical alignment mapped to the native gravity.
     *
     * @return the alignment, {@link VerticalAlignment#TOP} by default
     */
    public VerticalAlignment getVerticalAlignment() { return verticalAlignment; }
    /**
     * Returns the explicit background color.
     *
     * @return CSS color string, or {@code null} when the component default applies
     */
    public String getBgColor() { return bgColor; }
}
