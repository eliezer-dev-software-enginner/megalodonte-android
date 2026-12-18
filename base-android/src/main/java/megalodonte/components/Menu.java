package megalodonte.components;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Named group of menu commands, matching the desktop fluent API.
 * <p>
 * A menu is either a group of {@link MenuItem}s or a single command with its
 * own action; it cannot be both.
 * </p>
 */
public final class Menu {
    private String title;
    private final List<MenuItem> items = new ArrayList<>();
    private final Runnable action;

    /**
     * Creates an empty item group.
     *
     * @param title group title
     */
    public Menu(String title) { this(title, null); }
    /**
     * Creates a menu that is itself a command when {@code onClick} is given.
     *
     * @param title   menu title
     * @param onClick action run when the menu is chosen, or {@code null} for a
     *                group that holds items
     */
    public Menu(String title, Runnable onClick) {
        this.title = Objects.requireNonNull(title);
        this.action = onClick;
    }
    /**
     * Appends a command to this group.
     *
     * @param item command to append
     * @return this menu, for chaining
     * @throws IllegalStateException when this menu has its own action
     */
    public Menu addItem(MenuItem item) {
        if (action != null) throw new IllegalStateException("An action Menu cannot contain items");
        items.add(Objects.requireNonNull(item));
        return this;
    }
    /**
     * Fluent alias of {@link #addItem(MenuItem)}.
     *
     * @param item command to append
     * @return this menu, for chaining
     * @throws IllegalStateException when this menu has its own action
     */
    public Menu item(MenuItem item) { return addItem(item); }
    /**
     * Creates and appends a command.
     *
     * @param title  command text
     * @param action runs when the command is chosen
     * @return this menu, for chaining
     * @throws IllegalStateException when this menu has its own action
     */
    public Menu item(String title, Runnable action) { return addItem(new MenuItem(title, action)); }
    /**
     * Appends a command only when {@code condition} holds.
     *
     * @param condition whether to append the command
     * @param title     command text
     * @param action    runs when the command is chosen
     * @return this menu, for chaining
     * @throws IllegalStateException when appending to a menu with its own action
     */
    public Menu itemIf(boolean condition, String title, Runnable action) {
        return condition ? item(title, action) : this;
    }
    /**
     * Returns the commands in insertion order.
     *
     * @return an immutable copy; empty for an action menu
     */
    public List<MenuItem> getItems() { return List.copyOf(items); }
    /**
     * Tells whether this menu is a command rather than a group.
     *
     * @return {@code true} when created with an action
     */
    public boolean hasAction() { return action != null; }
    /**
     * Runs this menu's own action; called by the renderer when it is chosen.
     *
     * @throws IllegalStateException when this menu is a group without action
     */
    public void run() {
        if (action == null) throw new IllegalStateException("This Menu is a group and has no direct action");
        action.run();
    }
    /**
     * Returns the menu title.
     *
     * @return the title
     */
    public String getTitle() { return title; }
    /**
     * Changes the title. An already built Toolbar keeps the old text until
     * the screen is rendered again.
     *
     * @param title new title
     */
    public void setTitle(String title) { this.title = Objects.requireNonNull(title); }
    /**
     * Factory matching the desktop API.
     *
     * @param title group title
     * @return an empty item group
     */
    public static Menu of(String title) { return new Menu(title); }
    /**
     * Factory matching the desktop API.
     *
     * @param title  menu title
     * @param action action of the menu, or {@code null} for a group
     * @return the menu
     */
    public static Menu of(String title, Runnable action) { return new Menu(title, action); }
}
