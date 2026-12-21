package megalodonte.components;

import java.util.Objects;

/** Platform-independent command in a {@link Menu}. */
public final class MenuItem {
    private String title;
    private final Runnable action;
    private boolean showAsAction;

    /**
     * Creates a command that does nothing when chosen, e.g. a placeholder.
     *
     * @param title text shown in the menu
     */
    public MenuItem(String title) { this(title, () -> {}); }
    /**
     * Creates a command.
     *
     * @param title  text shown in the menu
     * @param action runs on the UI thread when the item is chosen
     */
    public MenuItem(String title, Runnable action) {
        this.title = Objects.requireNonNull(title);
        this.action = Objects.requireNonNull(action);
    }
    /**
     * Returns the menu text.
     *
     * @return the title
     */
    public String getTitle() { return title; }
    /**
     * Changes the menu text. An already built Toolbar keeps the old text
     * until the screen is rendered again.
     *
     * @param title new text
     */
    public void setTitle(String title) { this.title = Objects.requireNonNull(title); }
    /** Runs the command's action; called by the renderer when the item is chosen. */
    public void run() { action.run(); }
    /** Prefer showing this command on the Android Toolbar when space allows.
     * Honored only when the bar has a single menu group; otherwise the item
     * stays in the overflow menu.
     * @return this item, for chaining
     */
    public MenuItem showAsAction() { showAsAction = true; return this; }
    /**
     * Tells whether the item asked to appear on the Toolbar.
     *
     * @return {@code true} after {@link #showAsAction()}
     */
    public boolean isShowAsAction() { return showAsAction; }
    /**
     * Factory matching the desktop API.
     *
     * @param title text shown in the menu
     * @return a command without action
     */
    public static MenuItem of(String title) { return new MenuItem(title); }
    /**
     * Factory matching the desktop API.
     *
     * @param title  text shown in the menu
     * @param action runs when the item is chosen
     * @return the command
     */
    public static MenuItem of(String title, Runnable action) { return new MenuItem(title, action); }
}
