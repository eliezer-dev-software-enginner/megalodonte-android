package megalodonte.props;

public class ContainerProps extends LayoutProps<ContainerProps> implements megalodonte.contracts.ContainerPropsContract<ContainerProps>,
        megalodonte.contracts.GradientBackgroundContract<ContainerProps> {
    private String bgImage;
    private boolean themeBackground, themeSurface;
    private megalodonte.common_platform.LinearGradient bgGradient;
    /** Takes precedence over bgColor and theme backgrounds; a bgImage still wins. */
    @Override public ContainerProps bgGradient(megalodonte.common_platform.LinearGradient gradient) {
        bgGradient = java.util.Objects.requireNonNull(gradient); return this;
    }
    @Override public megalodonte.common_platform.LinearGradient getBgGradient() { return bgGradient; }
    @Override public ContainerProps bgColor(String value) { return super.bgColor(java.util.Objects.requireNonNull(value)); }
    @Override public ContainerProps fillWidth() { return super.fillWidth(); }
    public ContainerProps bgImage(String path) { bgImage = java.util.Objects.requireNonNull(path); return this; }
    public ContainerProps themeBackground() { themeBackground = true; themeSurface = false; return this; }
    public ContainerProps themeSurface() { themeSurface = true; themeBackground = false; return this; }
    public String getBgImage() { return bgImage; }
    public boolean isThemeBackground() { return themeBackground; }
    public boolean isThemeSurface() { return themeSurface; }
}
