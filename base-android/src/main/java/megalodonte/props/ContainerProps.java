package megalodonte.props;

/**
 * Layout options for a {@code Container}, a vertical layout that adds
 * background choices to {@link LayoutProps}.
 * <p>
 * The renderer picks one background, in this order of precedence:
 * {@link #bgImage(String)} (when the resource loads), {@link #bgGradient},
 * {@link #themeBackground()}, {@link #themeSurface()}, {@link #bgColor(String)};
 * with none of them the container is transparent. Theme backgrounds follow
 * theme changes because the renderer restyles the view on each theme update.
 */
public class ContainerProps extends LayoutProps<ContainerProps> implements megalodonte.contracts.ContainerPropsContract<ContainerProps>,
        megalodonte.contracts.GradientBackgroundContract<ContainerProps> {
    private String bgImage;
    private boolean themeBackground, themeSurface;
    private megalodonte.common_platform.LinearGradient bgGradient;
    /**
     * Takes precedence over bgColor and theme backgrounds; a bgImage still wins.
     *
     * @param gradient linear gradient painted as the background
     * @return these props, for chaining
     * @throws NullPointerException if {@code gradient} is {@code null}
     */
    @Override public ContainerProps bgGradient(megalodonte.common_platform.LinearGradient gradient) {
        bgGradient = java.util.Objects.requireNonNull(gradient); return this;
    }
    /**
     * Returns the background gradient.
     *
     * @return the gradient, or {@code null} when not set
     */
    @Override public megalodonte.common_platform.LinearGradient getBgGradient() { return bgGradient; }
    /**
     * Sets a solid background color. Unlike the inherited setter, {@code null}
     * is rejected; leave it unset for a transparent container. Image, gradient
     * and theme backgrounds take precedence.
     *
     * @param value CSS color
     * @return these props, for chaining
     * @throws NullPointerException if {@code value} is {@code null}
     */
    @Override public ContainerProps bgColor(String value) { return super.bgColor(java.util.Objects.requireNonNull(value)); }
    /**
     * Makes the container as wide as its parent (MATCH_PARENT). Overridden only
     * to satisfy {@code ContainerPropsContract}; the behavior is inherited.
     *
     * @return these props, for chaining
     */
    @Override public ContainerProps fillWidth() { return super.fillWidth(); }
    /**
     * Uses a picture as background, scaled to cover the whole container and
     * cropped around its center (like CSS {@code background-size: cover}).
     * The path is a classpath resource loaded with {@code Class.getResourceAsStream},
     * so it should start with {@code /} (e.g. {@code "/images/header.png"});
     * a relative path is resolved against the {@code megalodonte.props} package.
     * A missing or undecodable resource is ignored silently and the next
     * background in the precedence order is used.
     *
     * @param path classpath resource of the image
     * @return these props, for chaining
     * @throws NullPointerException if {@code path} is {@code null}
     */
    public ContainerProps bgImage(String path) { bgImage = java.util.Objects.requireNonNull(path); return this; }
    /**
     * Paints the current theme's {@code background} color; cancels {@link #themeSurface()}.
     *
     * @return these props, for chaining
     */
    public ContainerProps themeBackground() { themeBackground = true; themeSurface = false; return this; }
    /**
     * Paints the current theme's {@code surface} color; cancels {@link #themeBackground()}.
     *
     * @return these props, for chaining
     */
    public ContainerProps themeSurface() { themeSurface = true; themeBackground = false; return this; }
    /**
     * Returns the background image resource.
     *
     * @return classpath resource path, or {@code null} when not set
     */
    public String getBgImage() { return bgImage; }
    /**
     * Tells whether the theme background color is used.
     *
     * @return {@code true} after {@link #themeBackground()}
     */
    public boolean isThemeBackground() { return themeBackground; }
    /**
     * Tells whether the theme surface color is used.
     *
     * @return {@code true} after {@link #themeSurface()}
     */
    public boolean isThemeSurface() { return themeSurface; }
}
