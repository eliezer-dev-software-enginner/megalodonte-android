# Android navigation

`AndroidRouter` provides named routes and a back stack for Megalodonte Android
applications. It uses `Context.useView` to mount a fresh `ScreenComponent` at
each destination.

```java
MegalodonteApp.run(context -> {
    router = new AndroidRouter(context)
            .route("/list", () -> new ListScreen(router))
            .route("/editor", () -> new EditorScreen(router));
    router.start("/list");
});
```

Call `router.navigate("/editor")` from a button action. `router.back()` returns
`true` when it restores a previous route and `false` at the entry route. An
Android Activity can delegate its Back callback to it, then call the platform
default when it returns `false`.

See `applications/notas-rapidas` and `applications/habitos-diarios` in
`megalodonte-world` for sample routes.
