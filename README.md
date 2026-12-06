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
    implementation("com.github.eliezer-dev-software-enginner.megalodonte-android:megalodonte-base-android:0.0.1")
    implementation("com.github.eliezer-dev-software-enginner.megalodonte-android:megalodonte-bridge-android:0.0.1")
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
