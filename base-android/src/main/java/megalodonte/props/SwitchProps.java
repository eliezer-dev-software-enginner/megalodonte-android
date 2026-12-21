package megalodonte.props;

import megalodonte.base.theme.ThemeInterface;

/**
 * Visual properties for a native switch label.
 *
 * <p>The Android bridge reads only the fixed {@link #fontSize(int)} (theme body size when
 * unset) and the color from {@link #resolveTextColor(ThemeInterface)}. Other inherited
 * text props (reactive size, weight, family, tone, centering) are currently ignored for
 * switches; the label always uses the theme typography family. Track and thumb colors
 * come from the theme.
 */
public final class SwitchProps extends TextProps {
    // Separate from the TextProps color field (it hides it); null resolves to the theme textPrimary.
    private String textColor;

    /**
     * Sets the label font size.
     *
     * @param value font size, scaled by the bridge into sp; must be positive
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is not positive
     */
    @Override public SwitchProps fontSize(int value) {
        super.fontSize(value);
        return this;
    }

    /**
     * Sets the label color. Unlike {@link TextProps#textColor(String)}, it rejects blank
     * values and stores the color in this class only, so the inherited
     * {@link #getTextColor()} keeps returning {@code null}.
     *
     * @param value CSS-like color; must not be null or blank
     * @return these props, for chaining
     * @throws IllegalArgumentException if {@code value} is null or blank
     */
    public SwitchProps textColor(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Text color must not be blank");
        textColor = value;
        return this;
    }

    /**
     * Resolves the label color the bridge applies to the switch.
     *
     * @param theme the active theme, used when no color was set
     * @return the color set with {@link #textColor(String)}, or the theme {@code textPrimary}
     */
    public String resolveTextColor(ThemeInterface theme) {
        return textColor == null ? theme.colors().textPrimary() : textColor;
    }
}
