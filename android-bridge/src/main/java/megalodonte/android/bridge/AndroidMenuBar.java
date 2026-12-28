package megalodonte.android.bridge;

import android.content.Context;
import android.graphics.Color;
import android.view.SubMenu;
import android.view.ViewGroup;
import android.widget.Toolbar;
import megalodonte.base.theme.ThemeInterface;
import megalodonte.base.theme.ThemeManager;
import megalodonte.components.Menu;
import megalodonte.components.MenuBar;

/** Renders the shared MenuBar contract with Android's native overflow menu. */
public final class AndroidMenuBar {
    /** Static factory; not instantiable. */
    private AndroidMenuBar() { }

    /**
     * Builds a native Toolbar for a MenuBar. Menus with their own action become direct overflow
     * entries. When the bar has a single menu its items go straight into the toolbar menu, and
     * items marked {@code showAsAction} appear as toolbar buttons when there is room; with several
     * menus each one becomes an overflow submenu and all items stay inside it. Item ids are
     * sequential from 1 and only identify items inside this toolbar. The theme in effect is
     * applied at once.
     *
     * @param context context used to create the toolbar
     * @param bar     menu bar with menus, items, title, colors and padding
     * @return a full-width Toolbar whose items run the menu commands
     */
    public static Toolbar create(Context context, MenuBar bar) {
        Toolbar toolbar = new Toolbar(context);
        toolbar.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        applyLayout(toolbar, bar);
        int id = 1;
        boolean oneGroup = bar.getMenus().size() == 1;
        for (Menu group : bar.getMenus()) {
            if (group.hasAction()) {
                android.view.MenuItem action = toolbar.getMenu().add(
                        0, id++, android.view.Menu.NONE, group.getTitle());
                action.setShowAsAction(android.view.MenuItem.SHOW_AS_ACTION_NEVER);
                action.setOnMenuItemClickListener(clicked -> { megalodonte.base.Haptics.tap(); group.run(); return true; });
                continue;
            }
            android.view.Menu destination;
            if (oneGroup) destination = toolbar.getMenu();
            else {
                SubMenu submenu = toolbar.getMenu().addSubMenu(group.getTitle());
                submenu.getItem().setShowAsAction(android.view.MenuItem.SHOW_AS_ACTION_NEVER);
                destination = submenu;
            }
            for (megalodonte.components.MenuItem command : group.getItems()) {
                android.view.MenuItem item = destination.add(0, id++, android.view.Menu.NONE, command.getTitle());
                item.setShowAsAction(oneGroup && command.isShowAsAction()
                        ? android.view.MenuItem.SHOW_AS_ACTION_IF_ROOM | android.view.MenuItem.SHOW_AS_ACTION_WITH_TEXT
                        : android.view.MenuItem.SHOW_AS_ACTION_NEVER);
                item.setOnMenuItemClickListener(clicked -> { megalodonte.base.Haptics.tap(); command.run(); return true; });
            }
        }
        applyStyle(toolbar, bar, ThemeManager.theme());
        return toolbar;
    }

    /**
     * Removes the Toolbar's built-in content insets and title margins (16dp and more by default) so
     * the MenuBar padding alone decides the spacing, as on the desktop. Padding props are in dp,
     * ordered top, right, bottom, left, and converted to px with the display density.
     *
     * @param toolbar toolbar to adjust
     * @param bar     menu bar whose padding is applied
     */
    private static void applyLayout(Toolbar toolbar, MenuBar bar) {
        toolbar.setContentInsetsRelative(0, 0);
        toolbar.setContentInsetStartWithNavigation(0);
        toolbar.setContentInsetEndWithActions(0);
        toolbar.setTitleMargin(0, 0, 0, 0);
        int[] padding = bar.props().getPadding();
        float density = toolbar.getResources().getDisplayMetrics().density;
        toolbar.setPadding(
                Math.round(padding[3] * density),
                Math.round(padding[0] * density),
                Math.round(padding[1] * density),
                Math.round(padding[2] * density));
    }

        /**
         * Compatibility adapter for Activities that provide their title separately.
         * The title and subtitle given here replace the bar's own ones only until the next
         * {@link #applyStyle}, which writes the bar's title and subtitle again.
         *
         * @param context  context used to create the toolbar
         * @param bar      menu bar to render
         * @param title    toolbar title
         * @param subtitle toolbar subtitle, or {@code null}
         * @return the configured Toolbar
         */
        public static Toolbar create(Context context, MenuBar bar, String title, String subtitle) {
        Toolbar toolbar = create(context, bar);
        toolbar.setTitle(title);
        toolbar.setSubtitle(subtitle);
        return toolbar;
    }

    /**
     * Applies title, subtitle and colors to a Toolbar created by {@link #create(Context, MenuBar)}.
     * Background falls back to the theme {@code surface} and the foreground (title, subtitle and
     * the overflow "three dots" icon) to the theme {@code textPrimary}. Called again by the bridge
     * when the theme changes.
     *
     * @param toolbar toolbar to style
     * @param bar     menu bar with optional explicit colors
     * @param theme   theme that provides the fallbacks
     */
    public static void applyStyle(Toolbar toolbar, MenuBar bar, ThemeInterface theme) {
        toolbar.setTitle(bar.getTitle());
        toolbar.setSubtitle(bar.getSubtitle());
        toolbar.setBackgroundColor(color(bar.getBackgroundColor() == null
                ? theme.colors().surface() : bar.getBackgroundColor()));
        int foreground = color(bar.getTextColor() == null
                ? theme.colors().textPrimary() : bar.getTextColor());
        toolbar.setTitleTextColor(foreground);
        toolbar.setSubtitleTextColor(foreground);
        if (toolbar.getOverflowIcon() != null) toolbar.getOverflowIcon().setTint(foreground);
    }

    /**
     * @param value CSS-like color string
     * @return the ARGB color, parsed by {@link AndroidColors#parse(String)}
     */
    private static int color(String value) {
        return AndroidColors.parse(value);
    }
}
