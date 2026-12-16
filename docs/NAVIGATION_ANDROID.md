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
| `ctx.navigateAndCloseOthers(path)` | Shows the route and clears the back stack (desktop: closes the other windows). Suited to bottom navigation tabs. |
| `ctx.getParams()` | Values of the `${name}` segments of the current route. |
| `ctx.back()` / `ctx.canGoBack()` | Android only: previous route, if any. |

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
- Each visit builds a new screen instance. The back stack is not kept when the
  Activity is recreated (for example after a configuration change); the
  entrypoint is shown again.

## Legacy `AndroidRouter`

`megalodonte.application.AndroidRouter` (paths starting with `/`, suppliers
without context, manual Back wiring) still works but is deprecated. See
`applications/notas-rapidas` and `applications/habitos-diarios` for that style.
