# Android navigation

Android uses the same routing API as the desktop `megalodonte-router-desktop`:
routes in a `RouteTable`, screens built by a `ScreenFactory` that receives the
screen context, and `context.useRouter(router).start()`. Class and package names
match the desktop ones, so route tables and screens read the same on both.

```java
import megalodonte.base.route.Route;
import megalodonte.base.route.RouteProps;
import megalodonte.base.route.RouteTable;
import megalodonte.router.v5.Router;

MegalodonteApp.run(context -> {
    var routes = Set.of(
        new Route("HOME", HomeScreen::new, new RouteProps("Início")),
        new Route("DETAILS/${id}", DetailsScreen::new, new RouteProps("Detalhes"))
    );
    context.useRouter(new Router(new RouteTable(routes, "HOME"))).start();
});
```

A screen receives `megalodonte.base.route.v2.ScreenContextInterface`:

```java
public final class DetailsScreen implements ScreenComponent {
    private final ScreenContextInterface ctx;
    public DetailsScreen(ScreenContextInterface ctx) { this.ctx = ctx; }

    @Override public Component render() {
        String id = ctx.getParams().get("id");          // "42" for DETAILS/42
        return new Button("Voltar").onClick(ctx::back);
    }
}
```

| Call | Effect |
|------|--------|
| `ctx.navigate(path)` | Shows the route and keeps the current one on the back stack. Navigating to the route already shown does nothing. |
| `ctx.navigateAndCloseOthers(path)` | Shows the route and destroys every other screen, clearing the back stack (desktop: closes the other windows). Suited to leaving a flow, such as after logout; for tabs see below. |
| `ctx.getParams()` | Values of the `${name}` segments of the current route. |
| `ctx.back()` / `ctx.canGoBack()` | Android only: previous route, if any. |
| `ctx.backTo(path)` | Android only: returns to the most recent `path` on the back stack, destroying the screens above it; false when it is not there. |

## Screens kept alive

`navigate` keeps the current screen instance on the back stack instead of
destroying it: it receives `onHide()`, its views are released, its fields and
states stay. Back (or `backTo`) shows that same instance again: `render()` runs
again and `onShow()` follows (`onMount()` runs only on the first show). A screen
gets `onDestroy()` when it leaves the stack: Back past it, `backTo` above it,
`navigateAndCloseOthers`, or the app closing.

Native view state, such as a scroll position, is recreated by each `render()`.
Keep it in a `State` field of the screen to bring it back:

```java
private final State<Integer> scrollY = State.of(0);   // dp

@Override public Component render() {
    return new Scroll(content()).scrollY(scrollY);
}
```

### Bottom navigation tabs

Tabs are destinations of the same level. A common pattern keeps the start tab
underneath the others, so Back from any tab returns to it with its state, and
Back from the start tab leaves the app:

```java
void openTab(ScreenContextInterface ctx, String tab) {
    if (tab.equals("HOME")) { if (!ctx.backTo("HOME")) ctx.navigateAndCloseOthers("HOME"); return; }
    if (!ctx.backTo("HOME")) ctx.navigateAndCloseOthers("HOME");
    ctx.navigate(tab);
}
```

Navigation methods shared with desktop come from
`megalodonte.contracts.ScreenContextContract` in `megalodonte-core`; the desktop
`ScreenContextInterface` extends the same contract.

## Differences from desktop

- `RouteProps` holds only the screen title: width, height, resizable, icon and
  full screen are window concepts that do not exist on a phone.
- There is a single window: no `spawnWindow`, `selfStage`, `getJavaFXScene` or
  full-screen toggles.
- The system Back button walks the back stack. At the first route it falls back
  to the platform default (leaving the app). Both the legacy `onBackPressed`
  path (target SDK 35 and below) and the predictive back callback (opt-in or
  target SDK 36+) are handled by `MegalodonteActivity`.
- Screens on the back stack stay alive (see above); the desktop router still
  builds a new screen on each visit. The back stack is not kept when the
  Activity is recreated (for example after a configuration change); the
  entrypoint is shown again.

## Legacy `AndroidRouter`

`megalodonte.application.AndroidRouter` (paths starting with `/`, suppliers
without context, manual Back wiring) still works but is deprecated. See
`applications/notas-rapidas` and `applications/habitos-diarios` for that style.
