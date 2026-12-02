package megalodonte.props;

/** Insets for the native Android Toolbar rendered by {@code MenuBar}. */
public final class MenuBarProps implements megalodonte.contracts.MenuBarPropsContract<MenuBarProps> {
    private int paddingTop;
    private int paddingRight;
    private int paddingDown;
    private int paddingLeft;

    @Override public MenuBarProps paddingAll(int value) {
        int padding = nonnegative(value);
        paddingTop = paddingRight = paddingDown = paddingLeft = padding;
        return this;
    }
    @Override public MenuBarProps paddingTop(int value) { paddingTop = nonnegative(value); return this; }
    @Override public MenuBarProps paddingRight(int value) { paddingRight = nonnegative(value); return this; }
    @Override public MenuBarProps paddingDown(int value) { paddingDown = nonnegative(value); return this; }
    @Override public MenuBarProps paddingLeft(int value) { paddingLeft = nonnegative(value); return this; }

    public int[] getPadding() {
        return new int[] {paddingTop, paddingRight, paddingDown, paddingLeft};
    }

    private static int nonnegative(int value) {
        if (value < 0) throw new IllegalArgumentException("Negative menu bar padding");
        return value;
    }
}
