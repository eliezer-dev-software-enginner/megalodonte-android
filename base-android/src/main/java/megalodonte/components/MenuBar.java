package megalodonte.components;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import megalodonte.base.components.Component;
import megalodonte.props.MenuBarProps;

/**
 * Declarative menu bar. The Android bridge renders its menus in a native Toolbar.
 * <p>
 * With a single item group, its items go directly into the Toolbar menu and
 * those marked {@link MenuItem#showAsAction()} may appear as Toolbar buttons;
 * with several groups, each group becomes a submenu in the overflow menu. A
 * {@link Menu} with its own action becomes an overflow entry. Menus and
 * titles are read when the Toolbar is built; changes after mounting need a
 * new render.
 * </p>
 */
public final class MenuBar extends Component {
    private final List<Menu> menus = new ArrayList<>();
    private final MenuBarProps props;
    private String title = "";
    private String subtitle = "";
    private String backgroundColor;
    private String textColor;

    /** Creates an empty bar with default padding and theme colors. */
    public MenuBar() { this(new MenuBarProps()); }
    /**
     * Creates an empty bar.
     *
     * @param props layout options such as padding
     */
    public MenuBar(MenuBarProps props) { this.props = Objects.requireNonNull(props); }

    /**
     * Appends a menu group or action menu.
     *
     * @param menu menu to append
     * @return this bar, for chaining
     */
    public MenuBar addMenu(Menu menu) { menus.add(Objects.requireNonNull(menu)); return this; }
    /**
     * Fluent alias of {@link #addMenu(Menu)}.
     *
     * @param menu menu to append
     * @return this bar, for chaining
     */
    public MenuBar menu(Menu menu) { return addMenu(menu); }
    /**
     * Appends {@code menu} only when {@code condition} holds, so optional
     * menus can be declared inline. The menu is still built by the caller.
     *
     * @param condition whether to append the menu
     * @param menu      menu to append
     * @return this bar, for chaining
     */
    public MenuBar menuIf(boolean condition, Menu menu) { return condition ? addMenu(menu) : this; }
    /**
     * Builds and appends a group menu in one call.
     *
     * @param title group title (submenu label when the bar has several groups)
     * @param items commands of the group, in display order
     * @return this bar, for chaining
     */
    public MenuBar menu(String title, MenuItem... items) {
        Menu menu = new Menu(title);
        for (MenuItem item : items) menu.addItem(item);
        return addMenu(menu);
    }
    /** Sets the native Android Toolbar title.
     * @param value title text; empty by default
     * @return this bar, for chaining
     */
    public MenuBar title(String value) { title = Objects.requireNonNull(value); return this; }
    /** Sets the optional native Android Toolbar subtitle.
     * @param value subtitle text; empty by default
     * @return this bar, for chaining
     */
    public MenuBar subtitle(String value) { subtitle = Objects.requireNonNull(value); return this; }
    /** Overrides the theme surface used by the native Toolbar.
     * @param value CSS-style color
     * @return this bar, for chaining
     */
    public MenuBar bgColor(String value) { backgroundColor = Objects.requireNonNull(value); return this; }
    /** Overrides the theme primary text color for title, subtitle and overflow icon.
     * @param value CSS-style color
     * @return this bar, for chaining
     */
    public MenuBar textColor(String value) { textColor = Objects.requireNonNull(value); return this; }
    /**
     * Returns the menus in insertion order.
     *
     * @return an immutable copy of the menus
     */
    public List<Menu> getMenus() { return List.copyOf(menus); }
    /**
     * Returns the Toolbar title.
     *
     * @return the title; empty when unset
     */
    public String getTitle() { return title; }
    /**
     * Returns the Toolbar subtitle.
     *
     * @return the subtitle; empty when unset
     */
    public String getSubtitle() { return subtitle; }
    /**
     * Returns the background override.
     *
     * @return the color, or {@code null} to use the theme surface
     */
    public String getBackgroundColor() { return backgroundColor; }
    /**
     * Returns the text color override.
     *
     * @return the color, or {@code null} to use the theme primary text color
     */
    public String getTextColor() { return textColor; }
    /**
     * Returns the layout options.
     *
     * @return the props given to the constructor
     */
    public MenuBarProps props() { return props; }
    /**
     * Factory matching the desktop API.
     *
     * @return a new empty bar with default props
     */
    public static MenuBar of() { return new MenuBar(); }
}
