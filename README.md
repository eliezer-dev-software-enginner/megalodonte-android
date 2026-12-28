<p align="center">
  <img src="docs/images/megalodonte-logo.png" width="180" alt="Megalodonte logo">
</p>

# Megalodonte Android

Experimental Android backend for the Megalodonte UI framework. It renders
declarative Megalodonte components with native Android views, while shared state,
theme, and core contracts come from the common Megalodonte artifacts.

> Status: experimental. The supported API surface is still growing; see
> [Compatibility](docs/COMPATIBILITY.md) for the current matrix and gaps.

## What it provides

- Native rendering for Megalodonte components such as text, buttons, inputs,
  layout containers, scrolling, lists, conditional content, and supported data/media controls.
- Shared `State`/`ReadableState` reactivity and theme integration with the
  common Megalodonte core.
- `MegalodonteApp` and `ScreenComponent` lifecycle compatible with the classic
  Megalodonte application style.
- Android navigation through `AndroidRouter`.
- UI-thread helper `UI.runOnUi(...)` for returning background work to the main thread.

## Quick example

```java
import megalodonte.application.MegalodonteApp;
import megalodonte.base.components.Component;
import megalodonte.base.components.ScreenComponent;
import megalodonte.base.state.State;
import megalodonte.base.theme.ThemeManager;
import megalodonte.components.Button;
import megalodonte.components.Text;
import megalodonte.components.layout_components.Container;
import megalodonte.props.ButtonProps;
import megalodonte.props.ContainerProps;
import megalodonte.props.TextProps;
import megalodonte.theme.DefaultTheme;

public final class WelcomeScreen implements ScreenComponent {
    private final State<Integer> clicks = State.of(0);

    @Override
    public Component render() {
        return new Container(new ContainerProps().paddingAll(20)).children(
            new Text("Hello World", new TextProps().fontSize(50)),
            new Text(clicks.map(value -> "Clicks: " + value)),
            new Button("Click me", new ButtonProps()).onClick(() -> clicks.set(clicks.get() + 1))
        );
    }
}
```

In `Main`, configure the theme and start the app:

```java
ThemeManager.setTheme(new DefaultTheme());
MegalodonteApp.run(context -> context.useView(new WelcomeScreen()));
```

See the demo sources in [`app/src/main/java/my_app/`](app/src/main/java/my_app/)
and the [client API guide](docs/CLIENT_API.md).

## Themes

A theme is a `ThemeInterface`. Extend `DefaultTheme` to inherit every token and
override only what changes; add your own tokens through an interface that
extends `ThemeInterface`. This is how the DGB Confere app defines a light and a
dark theme:

```java
import megalodonte.base.theme.ThemeColors;
import megalodonte.base.theme.ThemeInterface;
import megalodonte.theme.DefaultTheme;

public final class Themes {

    /** App-specific tokens on top of the standard ones. */
    public interface CustomTheme extends ThemeInterface {
        String inputBgColor();
        String statusOnline();
    }

    private static class LightTheme extends DefaultTheme implements CustomTheme {
        @Override public ThemeColors colors() {
            return new ThemeColors(
                "#f8fafc", // background
                "#ffffff", // surface
                "#2563eb", // primary
                "#64748b", // secondary
                "#1e293b", // textPrimary
                "#64748b", // textSecondary
                "#cbd5e1", // border
                "#64748b", // placeholder
                "#dbeafe", // selection
                "#1d4ed8", // focusRing
                "#f1f5f9", // hover
                "#10b981", // success
                "#f59e0b", // warning
                "#ef4444"  // danger
            );
        }
        @Override public String inputBgColor() { return "#D7D7D79C"; }
        @Override public String statusOnline() { return "#4EB955"; }
    }

    private static class DarkTheme extends LightTheme {
        @Override public ThemeColors colors() {
            var light = super.colors();
            return new ThemeColors("#121212", light.surface(), light.primary(), light.secondary(),
                light.textPrimary(), light.textSecondary(), light.border(), light.placeholder(),
                light.selection(), light.focusRing(), light.hover(), light.success(),
                light.warning(), light.danger());
        }
    }

    public static final ThemeInterface LIGHT = new LightTheme();
    public static final ThemeInterface DARK = new DarkTheme();
}
```

Set the theme before the first screen and re-render when it changes:

```java
public final class MainActivity extends MegalodonteActivity {
    @Override
    protected void main() {
        ThemeManager.setTheme(Themes.LIGHT);
        MegalodonteApp.run(context -> {
            context.useRouter(new Router(new RouteTable(routes, "HOME"))).start();

            Consumer<ThemeInterface> listener = theme -> context.refreshView();
            ThemeManager.state().subscribe(listener);
            context.onClose(() -> ThemeManager.state().unsubscribe(listener));
        });
    }
}
```

Screens read the current theme inside `render()`; cast it to reach the custom
tokens:

```java
@Override
public Component render() {
    CustomTheme theme = (CustomTheme) ThemeManager.theme();
    return new Container(new ContainerProps().paddingAll(24)).children(
        new Text("Online", new TextProps().textColor(theme.statusOnline())),
        new Button("Dark mode", new ButtonProps().primary()).onClick(() ->
            ThemeManager.setTheme(ThemeManager.theme() == Themes.LIGHT ? Themes.DARK : Themes.LIGHT))
    );
}
```

How a theme change reaches the screen:

- **Automatically:** components that style themselves from the theme (screen
  background, inputs, selects, switches, cards, text without an explicit
  color, buttons by variant) are restyled in place by the bridge as soon as
  `ThemeManager.setTheme(...)` runs. Fields and `State` are untouched.
- **Through `refreshView()`:** values read in `render()`, such as
  `theme.colors().primary()` passed as a string or a custom token like
  `theme.statusOnline()`, are fixed in the tree. The listener above calls
  `context.refreshView()`, which runs `render()` again on the same screen
  instance, so those values follow the new theme while the screen's states
  keep their values.

## Components and API

Imports and fluent APIs follow the desktop Megalodonte. The full table, with
props and behavior, is in the [client API guide](docs/CLIENT_API.md#escopo-suportado).

| Area | Components |
| --- | --- |
| Layout | `Container`, `Column`, `Row` (static and reactive `items`, `whenEmpty`), `Stack`, `Scroll`, `FlowRow`, `GridFlow`, `Canva`, `Card`, `SpacerVertical`, `SpacerHorizontal` |
| Text and media | `Text` (`TextProps.center()` for centered paragraphs), `Image` (asset, drawable or file; fixed or `State<String>` source), `ResourceIcon` |
| Actions | `Button` (`.icon(...)`, `ButtonProps.iconOnRight()`), `Clickable`, `Swipeable`, `PullToRefresh`, `MenuBar` / `Menu` / `MenuItem` |
| Inputs | `Input`, `PasswordInput`, `TextAreaInput`, `Select`, `Checkbox`, `Switch`, `DatePicker` |
| Overlay | `Modal` (popup over the screen, controlled by `State<Boolean>`) |
| Data and status | `SimpleTable<T>`, `ProgressBar`, `CircleIndicator` |
| Shapes | `Square`, `Circle`, `Rectangle` (all styled by `ShapeProps`) |
| State and lifecycle | `State`, `ReadableState.map`, `ListState`, `Ref<T>`, `ScreenComponent` hooks, `UI.runOnUi` |

### Touch vibration

`Haptics.onTaps(true)`, called once in `main()`, gives a brief vibration to every
tap on a `Button`, `Clickable`, layout with `onClick`, `Checkbox`, `Switch`, menu
item and password eye. It is off by default. The system Back button keeps the
vibration Android gives it. For a single vibration, use `perform`:

```java
new Button("Delete").onClick(() -> {
    Haptics.perform(Haptics.Type.LONG_PRESS); // or TAP, CONFIRM, REJECT
    delete();
});
```

`LONG_PRESS` is one longer vibration and `REJECT`, for errors, is two quick ones.

It follows the system touch vibration setting. The library declares the `VIBRATE`
permission, granted at install without asking the user. The host must be a
`MegalodonteActivity`.

`Button.onLongPress` runs an action when the finger is held on the button. Return
`true` when it did something: the device gives the stronger vibration and the
release is not a tap. Return `false` to leave it as a normal tap:

```java
new Button("Selected").onClick(this::open).onLongPress(this::askToClear);
```

### New: pull to refresh

`PullToRefresh(refreshing, onRefresh, content)` reloads the content when the user
drags the screen down, like the Jetpack Compose `PullToRefreshBox`. The spinner
follows the state:

```java
private final State<Boolean> refreshing = State.of(false);

new PullToRefresh(refreshing, () -> {
    refreshing.set(true);
    loadInBackground(() -> UI.runOnUi(() -> refreshing.set(false)));
}, new Scroll(new Column().items(documents, this::card)));
```

It fills the space of its parent. A `Scroll` inside, at any depth, scrolls first;
the drag only refreshes when that scroll is at the top.

### New: swipe, rectangles, centered text and icon buttons

- `Swipeable(content)` lets the user drag any component sideways. The content
  follows the finger with resistance, moving at most 1.5 times the threshold,
  and springs back; a drag longer than `threshold(dp)` (48 dp by default) runs `onSwipeLeft` or `onSwipeRight`. Taps still reach the
  content and vertical drags still scroll the parent `Scroll`.
- `Rectangle(width, height, ShapeProps)` is a decorative shape in dp, with the
  same fill, border and `borderRadius` options as `Square`; useful for page
  indicators and dividers.
- `TextProps.center()` centers every line of a `Text`, including the wrapped
  lines of a long paragraph.
- A `Button` with an icon keeps text and icon side by side, 8 dp apart, centered
  in the button even when it fills the width. `ButtonProps.iconOnRight()` puts
  the icon after the text.

A slider built with them, from the DGB Confere landing screen:

```java
private final State<Integer> page = State.of(0);

Component slider(List<Slide> slides) {
    int last = slides.size() - 1;
    var current = page.map(slides::get);
    var dots = page.map(active -> IntStream.rangeClosed(0, last).mapToObj(i -> i == active).toList());

    return new Container(new ContainerProps().fillWidth().centerHorizontally()).children(
        new Swipeable(
            new Column(new ColumnProps().fillWidth().centerHorizontally()).items(current.map(List::of),
                slide -> new Image(slide.image(), slide.description(),
                    new ImageProps().width(260).height(240).preserveRatio(true)))
        )
            .onSwipeLeft(() -> page.set(Math.min(page.get() + 1, last)))
            .onSwipeRight(() -> page.set(Math.max(page.get() - 1, 0))),
        new Text(current.map(Slide::description), new TextProps().center()),
        new Row(new RowProps().spacingOf(6).centerHorizontally()).items(dots,
            active -> new Rectangle(active ? 24 : 16, 6, new ShapeProps()
                .bgColor(active ? "#2563eb" : "#cbd5e1").borderRadius(3))),
        new Button("Começar", new ButtonProps().primary().fillWidth().iconOnRight())
            .icon(new ResourceIcon("ic_arrow_right", "Avançar", 20))
            .onClick(this::start)
    );
}
```

### Reactive lists and empty states

`Column.items(state, factory)` and `Row.items(state, factory)` render a
`ListState` (or any `ReadableState<List<T>>`) and rebuild its views when the
list changes. Chain `whenEmpty(factory)` to show a placeholder while that list
is empty: it takes the place of the items and leaves when the first item
arrives.

```java
private final ListState<DocumentoEntrada> documentos = ListState.ofEmpty();

new Column(new ColumnProps().fillWidth().spacingOf(16))
    .items(documentos, doc -> itemCard(theme, doc))
    .whenEmpty(() -> Components.cardNoDataFounded(theme));
```

The factory runs each time the list becomes empty, so it must return a new
component. `whenEmpty` applies to the last `items(state, ...)` declared before
it, and throws `IllegalStateException` when there is none.

These lists are not virtualized: every item gets its native view, and every
change rebuilds the whole list. That suits lists of a few dozen items; there is
no `LazyColumn` yet.

## Suggestion: Lombok for screen constructors

Screens usually keep the `ScreenContextInterface` they receive (and sometimes
route arguments), which means one field plus a hand-written constructor per
screen. The framework does not require Lombok, but the author suggests it to
remove this boilerplate; `confere-dgb` uses it this way.

Add it only for compilation, so nothing is packaged in the APK:

```kotlin
dependencies {
    compileOnly("org.projectlombok:lombok:1.18.48")
    annotationProcessor("org.projectlombok:lombok:1.18.48")
}
```

Instead of:

```java
public final class ConferenciaScreen implements ScreenComponent {
    private final ScreenContextInterface ctx;
    public ConferenciaScreen(ScreenContextInterface ctx) { this.ctx = ctx; }
```

write:

```java
@RequiredArgsConstructor
public final class ConferenciaScreen implements ScreenComponent {
    private final ScreenContextInterface ctx;
```

`@RequiredArgsConstructor` only takes the `final` fields that have **no value in
their declaration**. Screen state initialized where it is declared stays out of
the constructor:

```java
@RequiredArgsConstructor
public final class OperacaoScreen implements ScreenComponent {
    private final ScreenContextInterface ctx;           // constructor parameter
    private final HomeScreen.Operacao operacao;         // constructor parameter
    private final State<Integer> scrollY = State.of(0); // internal state, not a parameter

    // generated: OperacaoScreen(ScreenContextInterface ctx, HomeScreen.Operacao operacao)
}
```

Suggested rule:

- Use `@RequiredArgsConstructor` when the screen only keeps what it receives;
  give every internal `final` field (`State`, timers, helpers) its value in the
  declaration.
- Write the constructor by hand when a `final` field must be computed from a
  parameter. The annotation has no constructor body, and a declaration such as
  `private final X x = new X(ctx);` does not compile because `ctx` is not yet
  assigned.
- Parameters follow field order. Reordering fields changes the signature; with
  two parameters of the same type (two `String`s, for example) callers still
  compile with the values swapped, so keep those fields in a stable order or
  write the constructor by hand.

## Modules

| Module | Responsibility |
| --- | --- |
| `megalodonte-base-android` (`base-android/`) | Android client facades, runtime, and neutral reactive sources compiled for Android. |
| `megalodonte-bridge-android` (`android-bridge/`) | Native renderers, properties/events, theme application, insets, and lifecycle integration. |
| `app` | Demo `Main`, `WelcomeScreen`, and minimal Activity wiring. |

## Requirements

- JDK 17 for the Android Gradle build.
- Android SDK Platform 35 and a compatible Android SDK installation.
- An Android 15 (API 35) device or emulator for running the demo.
- The common Megalodonte checkouts required by `settings.gradle.kts`
  (`megalodonte-core`, `megalodonte-theme`, and `megalodonte-reactivity`).

See [Getting started](docs/GETTING_STARTED.md) for environment setup and
command-line verification.

Generated applications resolve both published modules from JitPack. They use
`com.github.eliezer-dev-software-enginner.megalodonte-android` as the group and
pin `megalodonte-base-android` and `megalodonte-bridge-android` independently.
Passing `--mavenLocal` to the CLI keeps the local `megalodonte:*` workflow.

The current published release is `0.0.1`:

```kotlin
repositories { maven { url = uri("https://jitpack.io") } }
dependencies {
    implementation("com.github.eliezer-dev-software-enginner.megalodonte-android:megalodonte-base-android:0.0.2")
    implementation("com.github.eliezer-dev-software-enginner.megalodonte-android:megalodonte-bridge-android:0.0.2")
}
```

The bridge depends on the base module. Applications that only need the neutral
Android API may depend on `megalodonte-base-android` directly; applications that
render native Android views should use both modules.

## Build

From the repository root:

```powershell
./gradlew.bat :megalodonte-base-android:check :app:assembleDebug :app:lintDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Documentation

- [Getting started](docs/GETTING_STARTED.md)
- [Client API](docs/CLIENT_API.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Compatibility matrix](docs/COMPATIBILITY.md)
- [Android navigation](docs/NAVIGATION_ANDROID.md)
- [References](docs/REFERENCES.md)
- [Context](docs/CONTEXT.md)
- [Decisions](docs/DECISIONS.md)
- [TODO](docs/TODO.md)

## License

This project is licensed under the [MIT License](LICENSE).
