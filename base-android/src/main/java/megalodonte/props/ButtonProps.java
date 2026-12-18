package megalodonte.props;

import megalodonte.base.state.State;
import megalodonte.base.state.ReadableState;
import megalodonte.base.theme.ThemeInterface;
import megalodonte.common_platform.ButtonSize;
import megalodonte.common_platform.ButtonStyle;
import megalodonte.common_platform.ButtonVariant;

/**
 * Appearance of a native Android {@code Button}: semantic variant (theme color),
 * style (filled, outlined or text), size preset, explicit colors, border, padding,
 * gradient and icon placement.
 *
 * <p>Explicit values are stored as given; the {@code resolve*} methods apply the same
 * theme fallback rules as the desktop (JavaFX) {@code ButtonProps}, so the Android
 * bridge only has to turn the resolved values into native drawables. All lengths are
 * in dp; font sizes are scaled sp.
 */
public class ButtonProps extends TextProps implements megalodonte.contracts.ButtonPropsContract<ButtonProps>,
        megalodonte.contracts.GradientBackgroundContract<ButtonProps>, DashedBorder<ButtonProps> {
    // 0 means "not dashed"; borderDashed only accepts positive values.
    private int borderDash, borderGap;
    /**
     * Draws the button border dashed. On Android this also turns the border on for
     * every style: the bridge strokes at least 1dp even when the resolved border width
     * is 0 (for example a FILLED button without {@link #borderWidth(int)}).
     *
     * @param dash length of each dash, in dp; must be positive
     * @param gap space between dashes, in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code dash} or {@code gap} is not positive
     */
    @Override public ButtonProps borderDashed(int dash, int gap) { DashedBorder.requirePositive(dash, gap); borderDash = dash; borderGap = gap; return this; }
    /**
     * Tells the bridge whether to stroke the border with dashes instead of a solid line.
     *
     * @return {@code true} once {@link #borderDashed(int, int)} was called
     */
    @Override public boolean isBorderDashed() { return borderDash > 0; }
    /**
     * Dash length used when the border is dashed.
     *
     * @return the dash length in dp, or 0 when the border is solid
     */
    @Override public int getBorderDash() { return borderDash; }
    /**
     * Gap between dashes used when the border is dashed.
     *
     * @return the gap in dp, or 0 when the border is solid
     */
    @Override public int getBorderGap() { return borderGap; }
    private boolean fillWidth;
    // -2 = ViewGroup.LayoutParams.WRAP_CONTENT: the height follows text, padding and size preset.
    private int height = -2;

    private megalodonte.base.state.ReadableState<String> bgColorState;
    /** Reactive border color; {@code null} when the border color is fixed. */
    private megalodonte.base.state.ReadableState<String> borderColorState;

    // Sentinel for a padding side that was never set: the side falls back to the size preset.
    private static final int UNSET = -1;

    private ButtonVariant variant = ButtonVariant.PRIMARY;
    private ButtonStyle style = ButtonStyle.FILLED;
    private ButtonSize size = ButtonSize.MEDIUM;
    private String bgColor, borderColor;
    // 0 = use the theme/style default (see resolveBorderWidth and resolveBorderRadius).
    private int borderWidth, borderRadius;
    private int paddingTop = UNSET, paddingRight = UNSET, paddingDown = UNSET, paddingLeft = UNSET;
    private boolean iconOnRight;
    private megalodonte.common_platform.LinearGradient bgGradient;

    /**
     * Fills the button with a gradient; only the FILLED style paints it. Takes precedence over bgColor.
     * OUTLINED and TEXT buttons keep a transparent background even with a gradient set.
     *
     * @param gradient the gradient to paint; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code gradient} is null
     */
    @Override public ButtonProps bgGradient(megalodonte.common_platform.LinearGradient gradient) {
        bgGradient = java.util.Objects.requireNonNull(gradient); return this;
    }
    /**
     * Raw gradient as configured, regardless of the button style. The renderer uses
     * {@link #resolveBackgroundGradient()} instead, which honors the FILLED-only rule.
     *
     * @return the configured gradient, or {@code null} when none was set
     */
    @Override public megalodonte.common_platform.LinearGradient getBgGradient() { return bgGradient; }
    /**
     * The gradient to paint, or null when the button is not FILLED or has none.
     * When this returns {@code null} the bridge paints {@link #resolveBackgroundColor(ThemeInterface)}.
     *
     * @return the gradient for a FILLED button, otherwise {@code null}
     */
    public megalodonte.common_platform.LinearGradient resolveBackgroundGradient() {
        return style == ButtonStyle.FILLED ? bgGradient : null;
    }

    /**
     * Sets a fixed font size, replacing any reactive size; it overrides the size preset
     * font (13/14/16 for SMALL/MEDIUM/LARGE).
     *
     * @param value font size, scaled by the bridge into sp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive
     */
    @Override public ButtonProps fontSize(int value) { super.fontSize(value); return this; }
    /**
     * Binds the font size to a state; the bridge restyles the button whenever it changes.
     * A {@code null} state value falls back to the size preset font.
     *
     * @param state source of the font size; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public ButtonProps fontSize(ReadableState<Integer> state) { super.fontSize(state); return this; }
    /**
     * Writable-state overload of {@link #fontSize(ReadableState)}, kept so callers
     * passing a {@code State} resolve to a covariant {@code ButtonProps} return.
     *
     * @param state source of the font size; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public ButtonProps fontSize(State<Integer> state) { super.fontSize(state); return this; }
    /**
     * Sets a fixed font weight, replacing any reactive weight. The Android renderer
     * only distinguishes {@code "bold"} (case-insensitive) from normal.
     *
     * @param value weight name, or {@code null} for normal
     * @return these props, for chaining
     */
    @Override public ButtonProps fontWeight(String value) { super.fontWeight(value); return this; }
    /**
     * Binds the font weight to a state; the bridge restyles the button whenever it changes.
     *
     * @param state source of the weight name; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public ButtonProps fontWeight(ReadableState<String> state) { super.fontWeight(state); return this; }
    /**
     * Writable-state overload of {@link #fontWeight(ReadableState)}.
     *
     * @param state source of the weight name; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public ButtonProps fontWeight(State<String> state) { super.fontWeight(state); return this; }
    /**
     * Sets a fixed label color, replacing any reactive color. Overrides the style
     * default computed by {@link #resolveTextColor(ThemeInterface)}; an icon without its
     * own tint follows this color too.
     *
     * @param value CSS-like color (for example {@code "#FFFFFF"}), or {@code null} for the style default
     * @return these props, for chaining
     */
    @Override public ButtonProps textColor(String value) { super.textColor(value); return this; }
    /**
     * Binds the label color to a state; the bridge restyles the button whenever it changes.
     * A {@code null} state value falls back to the style default.
     *
     * @param state source of the color; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public ButtonProps textColor(ReadableState<String> state) { super.textColor(state); return this; }
    /**
     * Writable-state overload of {@link #textColor(ReadableState)}.
     *
     * @param state source of the color; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code state} is null
     */
    @Override public ButtonProps textColor(State<String> state) { super.textColor(state); return this; }
    /**
     * Sets the label font family; {@code null} or unset uses the theme typography family.
     *
     * @param value family name passed to {@code Typeface.create}
     * @return these props, for chaining
     */
    @Override public ButtonProps fontFamily(String value) { super.fontFamily(value); return this; }
    /**
     * Shortcut for {@code fontWeight("bold")}.
     *
     * @return these props, for chaining
     */
    @Override public ButtonProps bold() { super.bold(); return this; }
    /**
     * Makes the button as wide as its parent ({@code MATCH_PARENT}) instead of wrapping
     * its content. With an icon, the bridge keeps icon and label centered together.
     *
     * @return these props, for chaining
     */
    public ButtonProps fillWidth() { fillWidth = true; return this; }
    /**
     * Fixes the button height instead of letting text, padding and size preset define it.
     *
     * @param value height in dp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive
     */
    public ButtonProps height(int value) { if (value <= 0) throw new IllegalArgumentException("Button height must be positive"); height = value; return this; }
    /**
     * Whether the bridge should use {@code MATCH_PARENT} as the button width.
     *
     * @return {@code true} after {@link #fillWidth()}; {@code false} (wrap content) by default
     */
    public boolean isFillWidth() { return fillWidth; }
    /**
     * Height requested for the native button.
     *
     * @return the height in dp, or -2 (wrap content, the default) when {@link #height(int)} was not called;
     *         the bridge treats any negative value as wrap content
     */
    public int getHeight() { return height; }


    /**
     * Sets the semantic variant, which picks the theme accent color and, for
     * {@code DISABLED}, also disables the native button.
     *
     * @param v the variant; {@code null} is not rejected here but fails when the theme is resolved
     * @return these props, for chaining
     */
    public ButtonProps variant(ButtonVariant v) { variant = v; return this; }
    /**
     * Uses the theme primary color (the default variant).
     *
     * @return these props, for chaining
     */
    public ButtonProps primary()   { variant = ButtonVariant.PRIMARY; return this; }
    /**
     * Uses the theme secondary color.
     *
     * @return these props, for chaining
     */
    public ButtonProps secondary() { variant = ButtonVariant.SECONDARY; return this; }
    /**
     * Uses the theme success color.
     *
     * @return these props, for chaining
     */
    public ButtonProps success()   { variant = ButtonVariant.SUCCESS; return this; }
    /**
     * Uses the theme warning color.
     *
     * @return these props, for chaining
     */
    public ButtonProps warning()   { variant = ButtonVariant.WARNING; return this; }
    /**
     * Uses the theme danger color.
     *
     * @return these props, for chaining
     */
    public ButtonProps danger()    { variant = ButtonVariant.DANGER; return this; }
    /**
     * Uses a transparent accent; a FILLED ghost button shows its label in the theme
     * secondary text color.
     *
     * @return these props, for chaining
     */
    public ButtonProps ghost()     { variant = ButtonVariant.GHOST; return this; }
    /**
     * Uses the theme secondary text color and disables the native button, so it no
     * longer receives clicks.
     *
     * @return these props, for chaining
     */
    public ButtonProps disabled()  { variant = ButtonVariant.DISABLED; return this; }

    /**
     * Sets how the accent color is applied: as background (FILLED), as border and label
     * (OUTLINED) or as label only (TEXT).
     *
     * @param s the style; {@code null} is not rejected here but fails when the theme is resolved
     * @return these props, for chaining
     */
    public ButtonProps style(ButtonStyle s) { style = s; return this; }
    /**
     * Accent color as background, white label (the default style).
     *
     * @return these props, for chaining
     */
    public ButtonProps filled()   { style = ButtonStyle.FILLED; return this; }
    /**
     * Transparent background with an accent-colored border (theme width, at least 1dp) and label.
     *
     * @return these props, for chaining
     */
    public ButtonProps outlined() { style = ButtonStyle.OUTLINED; return this; }
    /**
     * Transparent background, no border, accent-colored label.
     *
     * @return these props, for chaining
     */
    public ButtonProps text()     { style = ButtonStyle.TEXT; return this; }

    /**
     * Picks the font size and default padding preset (see {@link #preset()}).
     *
     * @param s the size; {@code null} is not rejected here but fails when the preset is resolved
     * @return these props, for chaining
     */
    public ButtonProps size(ButtonSize s) { size = s; return this; }
    /**
     * Font 13, padding 4dp vertical and 10dp horizontal.
     *
     * @return these props, for chaining
     */
    public ButtonProps small()  { size = ButtonSize.SMALL; return this; }
    /**
     * Font 14, padding 8dp vertical and 16dp horizontal (the default size).
     *
     * @return these props, for chaining
     */
    public ButtonProps medium() { size = ButtonSize.MEDIUM; return this; }
    /**
     * Font 16, padding 11dp vertical and 22dp horizontal.
     *
     * @return these props, for chaining
     */
    public ButtonProps large()  { size = ButtonSize.LARGE; return this; }

    /**
     * Overrides the variant accent color. Because the accent also drives the OUTLINED
     * border and the OUTLINED/TEXT label, this is not only a background color.
     * A reactive color set with {@link #bgColor(ReadableState)} wins while its value is non-null.
     *
     * @param c CSS-like color, or {@code null} to go back to the variant color
     * @return these props, for chaining
     */
    public ButtonProps bgColor(String c) { bgColor = c; return this; }
    /**
     * Binds the accent color to a state; the bridge restyles the button on every change.
     * While the state holds {@code null}, the fixed {@link #bgColor(String)} or the
     * variant color is used.
     *
     * @param c source of the accent color; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code c} is null
     */
    public ButtonProps bgColor(megalodonte.base.state.ReadableState<String> c) { bgColorState = java.util.Objects.requireNonNull(c); return this; }
    /**
     * Same as {@link #bgColor(ReadableState)}, named explicitly for callers holding a
     * writable {@code State}.
     *
     * @param c source of the accent color; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code c} is null
     */
    public ButtonProps bgColorState(State<String> c) { return bgColor(c); }
    /**
     * Reactive accent color; the bridge subscribes to it to restyle the button.
     *
     * @return the bound state, or {@code null} when the color is fixed
     */
    public megalodonte.base.state.ReadableState<String> getBgColorState() { return bgColorState; }
    /**
     * Sets the border color. It does not turn the border on by itself: a FILLED or TEXT
     * button only shows it with {@link #borderWidth(int)} or {@link #borderDashed(int, int)}.
     *
     * @param c CSS-like color, or {@code null} to use the accent color
     * @return these props, for chaining
     */
    public ButtonProps borderColor(String c) { borderColor = c; return this; }
    /**
     * Binds the border color to a state; the bridge restyles the button on every change.
     * Like {@link #borderColor(String)}, it does not turn the border on by itself. While the
     * state holds {@code null}, the fixed {@link #borderColor(String)} or the accent color is used.
     *
     * @param c source of the border color; must not be null
     * @return these props, for chaining
     * @throws NullPointerException if {@code c} is null
     */
    public ButtonProps borderColor(megalodonte.base.state.ReadableState<String> c) { borderColorState = java.util.Objects.requireNonNull(c); return this; }
    /**
     * Reactive border color; the bridge subscribes to it to restyle the button.
     *
     * @return the bound state, or {@code null} when the border color is fixed
     */
    public megalodonte.base.state.ReadableState<String> getBorderColorState() { return borderColorState; }
    /**
     * Sets the border width. Values of 0 or less are not rejected; they mean "use the
     * style default" (theme width for OUTLINED, none otherwise).
     *
     * @param w border width in dp
     * @return these props, for chaining
     */
    public ButtonProps borderWidth(int w) { borderWidth = w; return this; }
    /**
     * Sets the corner radius. Values of 0 or less are not rejected; they fall back to the
     * theme {@code radiusMd}, so a square-cornered button needs a theme radius of 0.
     *
     * @param r corner radius in dp
     * @return these props, for chaining
     */
    public ButtonProps borderRadius(int r) { borderRadius = r; return this; }
    /**
     * Places the button icon after the label (end side) instead of before it.
     *
     * @return these props, for chaining
     */
    public ButtonProps iconOnRight() { iconOnRight = true; return this; }
    /**
     * Whether the bridge should put the icon on the end side of the label.
     *
     * @return {@code true} after {@link #iconOnRight()}; {@code false} (icon at start) by default
     */
    public boolean isIconOnRight() { return iconOnRight; }

    /**
     * Sets the same padding on all four sides, replacing the size preset padding.
     * Passing -1 is the same as never setting it (the preset is used); other negative
     * values are not rejected.
     *
     * @param u padding in dp
     * @return these props, for chaining
     */
    public ButtonProps paddingAll(int u) { paddingTop = paddingRight = paddingDown = paddingLeft = u; return this; }
    /**
     * Sets the top padding; -1 restores the size preset value.
     *
     * @param u padding in dp
     * @return these props, for chaining
     */
    public ButtonProps paddingTop(int u) { paddingTop = u; return this; }
    /**
     * Sets the right padding; -1 restores the size preset value.
     *
     * @param u padding in dp
     * @return these props, for chaining
     */
    public ButtonProps paddingRight(int u) { paddingRight = u; return this; }
    /**
     * Sets the bottom padding; -1 restores the size preset value.
     *
     * @param u padding in dp
     * @return these props, for chaining
     */
    public ButtonProps paddingDown(int u) { paddingDown = u; return this; }
    /**
     * Sets the left padding; -1 restores the size preset value.
     *
     * @param u padding in dp
     * @return these props, for chaining
     */
    public ButtonProps paddingLeft(int u) { paddingLeft = u; return this; }

    /**
     * Semantic variant; the bridge disables the native button when it is {@code DISABLED}.
     *
     * @return the variant, {@code PRIMARY} by default
     */
    public ButtonVariant getVariant() { return variant; }

    // ---- Resolução (mesmas regras do ButtonProps.applyTheme do JavaFX, sem tipos Android) ----

    /**
     * Default typography and padding for a {@link ButtonSize}.
     *
     * @param fontSize label font size used when no explicit font size is set
     * @param paddingH left and right padding, in dp
     * @param paddingV top and bottom padding, in dp
     */
    private record SizePreset(int fontSize, int paddingH, int paddingV) {}

    /**
     * Returns the preset for the current size. The numbers mirror the JavaFX button so
     * both platforms render the same proportions.
     *
     * @return the preset for {@link #size(ButtonSize)}
     * @throws NullPointerException if the size was set to {@code null}
     */
    private SizePreset preset() {
        return switch (size) {
            case SMALL -> new SizePreset(13, 10, 4);
            case MEDIUM -> new SizePreset(14, 16, 8);
            case LARGE -> new SizePreset(16, 22, 11);
        };
    }

    /**
     * Resolves the accent color that drives background (FILLED), border and label
     * (OUTLINED/TEXT). Priority: non-null value of the reactive color, then the fixed
     * {@link #bgColor(String)}, then the theme color for the variant
     * ({@code GHOST} is {@code "transparent"}, {@code DISABLED} is the secondary text color).
     *
     * @param theme the active theme, used for the variant fallback
     * @return a CSS-like color string, never {@code null} for a well-formed theme
     * @throws NullPointerException if the variant was set to {@code null}
     */
    public String resolveAccentColor(ThemeInterface theme) {
        if (bgColorState != null && bgColorState.get() != null) return bgColorState.get();
        if (bgColor != null) return bgColor;
        return switch (variant) {
            case SECONDARY -> theme.colors().secondary();
            case SUCCESS -> theme.colors().success();
            case WARNING -> theme.colors().warning();
            case DANGER -> theme.colors().danger();
            case GHOST -> "transparent";
            case DISABLED -> theme.colors().textSecondary();
            case PRIMARY -> theme.colors().primary();
        };
    }

    /**
     * Resolves the solid background: the accent color for FILLED buttons and
     * transparent for OUTLINED and TEXT. Used only when no gradient applies.
     *
     * @param theme the active theme
     * @return a CSS-like color string
     */
    public String resolveBackgroundColor(ThemeInterface theme) {
        return style == ButtonStyle.FILLED ? resolveAccentColor(theme) : "transparent";
    }

    /**
     * Resolves the label color. An explicit color wins (the reactive one when bound, even
     * if the fixed one is also set); otherwise FILLED buttons get white, except GHOST and
     * DISABLED which get the theme secondary text color, and OUTLINED/TEXT buttons use
     * the accent color. The text tone inherited from {@link TextProps} is not used.
     *
     * @param theme the active theme
     * @return a CSS-like color string
     */
    public String resolveTextColor(ThemeInterface theme) {
        String explicit = getTextColorState() == null ? getTextColor() : getTextColorState().get();
        if (explicit != null) return explicit;
        return switch (style) {
            case FILLED -> (variant == ButtonVariant.GHOST || variant == ButtonVariant.DISABLED)
                    ? theme.colors().textSecondary() : "white";
            case OUTLINED, TEXT -> resolveAccentColor(theme);
        };
    }

    /**
     * Resolves the border width: the explicit width when positive, otherwise the theme
     * width (at least 1dp, so an outline never disappears with a 0 theme width) for
     * OUTLINED and 0 (no border) for FILLED and TEXT. The bridge raises a dashed border
     * to at least 1dp on its own.
     *
     * @param theme the active theme
     * @return border width in dp; 0 means no border
     */
    public int resolveBorderWidth(ThemeInterface theme) {
        if (borderWidth > 0) return borderWidth;
        return style == ButtonStyle.OUTLINED ? Math.max(1, theme.border().width()) : 0;
    }

    /**
     * Resolves the border color: the current value of {@link #borderColor(ReadableState)} when
     * bound and not {@code null}, else the explicit {@link #borderColor(String)}, else the accent color.
     *
     * @param theme the active theme
     * @return a CSS-like color string
     */
    public String resolveBorderColor(ThemeInterface theme) {
        String bound = borderColorState == null ? null : borderColorState.get();
        if (bound != null) return bound;
        return borderColor != null ? borderColor : resolveAccentColor(theme);
    }

    /**
     * Resolves the corner radius: the explicit radius when positive, else the theme {@code radiusMd}.
     *
     * @param theme the active theme
     * @return corner radius in dp
     */
    public int resolveBorderRadius(ThemeInterface theme) {
        return borderRadius > 0 ? borderRadius : theme.border().radiusMd();
    }

    /**
     * Resolves the label font size: the reactive size when bound (even if its value is
     * {@code null}, in which case the preset is used), else the fixed size, else the
     * size preset (13, 14 or 16). The bridge scales the result before applying it as sp.
     *
     * @return font size before platform scaling
     */
    public int resolveFontSize() {
        Integer current = getFontSizeState() == null ? getFontSize() : getFontSizeState().get();
        return current != null ? current : preset().fontSize();
    }

    /**
     * Resolves the padding as {top, right, bottom, left} in units the bridge converts to dp.
     * A side that was never set (or set to -1) falls back to the size preset. Example: a MEDIUM button with only {@code paddingTop(2)} resolves to {@code {2, 16, 8, 16}}.
     * The bridge reorders it to Android's left, top, right, bottom when applying it.
     *
     * @return a new four-element array in dp, in top, right, bottom, left order
     */
    public int[] resolvePaddingUnits() {
        var p = preset();
        return new int[] {
                paddingTop != UNSET ? paddingTop : p.paddingV(),
                paddingRight != UNSET ? paddingRight : p.paddingH(),
                paddingDown != UNSET ? paddingDown : p.paddingV(),
                paddingLeft != UNSET ? paddingLeft : p.paddingH()
        };
    }


}
