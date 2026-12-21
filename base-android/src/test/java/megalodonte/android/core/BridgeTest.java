package megalodonte.android.core;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import megalodonte.application.Context;
import megalodonte.application.MegalodonteApp;
import megalodonte.base.components.Component;
import megalodonte.base.components.ScreenComponent;
import megalodonte.base.state.State;
import megalodonte.components.Button;
import megalodonte.components.Menu;
import megalodonte.components.MenuBar;
import megalodonte.components.MenuItem;
import megalodonte.components.Text;
import megalodonte.components.layout_components.Container;
import megalodonte.props.ContainerProps;
import megalodonte.props.MenuBarProps;
import megalodonte.props.TextProps;
import megalodonte_app1_welcome.WelcomeAppTest;
import megalodonte.base.theme.ThemeInterface;
import megalodonte.contracts.BackendContract;

/** Contract and source-compatibility tests; no Android/JUnit dependency. */
public final class BridgeTest {
    static final class FakeBridge implements NativeBridge {
        Consumer<Event> events;
        Component root;
        final Map<String, String> texts = new HashMap<>();
        final Map<String, Object> values = new HashMap<>();
        final Map<String, List<Component>> lists = new HashMap<>();
        int closeCount;
        @Override public void mount(Component root, Consumer<Event> events) {
            this.root = root; this.events = events; texts.clear(); index(root);
        }
        private void index(Component component) {
            if (component instanceof Text text) texts.put(component.bridgeId(), text.value());
            component.children().forEach(this::index);
        }
        @Override public void setText(String id, String value) { texts.put(id, value); }
        @Override public void setValue(String id, Object value) { values.put(id, value); if (value instanceof String text) texts.put(id, text); }
        @Override public void setChildren(String id, List<Component> children) {
            lists.put(id, List.copyOf(children));
            children.forEach(this::index);
        }
        @Override public void close() { closeCount++; }
        @Override public void applyTheme(ThemeInterface theme) { }
        @Override public BackendContract contract() { return new BackendContract("test", 1, java.util.EnumSet.allOf(megalodonte.contracts.Capability.class)); }
        void click(Button button) { events.accept(new Event(button.bridgeId(), "click")); }
    }
    static final class CounterScreen implements ScreenComponent {
        final State<Integer> clicks = State.of(0);
        int mounts, destroys;
        Text text;
        Button button;
        @Override public Component render() {
            text = new Text(clicks.map(value -> "Cliques: " + value), new TextProps().fontSize(30));
            button = new Button("Incrementar").onClick(() -> clicks.set(clicks.get() + 1));
            return new Container(new ContainerProps().paddingAll(20)).children(text, button);
        }
        @Override public void onMount() { mounts++; }
        @Override public void onDestroy() { destroys++; }
        @Override public Map<String, String> saveState() { return Map.of("clicks", clicks.get().toString()); }
        @Override public void restoreState(Map<String, String> saved) {
            clicks.set(Integer.parseInt(saved.getOrDefault("clicks", "0")));
        }
    }
    static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        int[] menuCalls = {0};
        MenuBarProps menuBarProps = new MenuBarProps()
                .paddingTop(1).paddingRight(2).paddingDown(3).paddingLeft(4);
        MenuBar menuBar = new MenuBar(menuBarProps)
                .title("Meu app")
                .subtitle("Área principal")
                .bgColor("#112233")
                .textColor("#FFFFFF")
                .menu(new Menu("Projeto")
                .item("Novo", () -> menuCalls[0]++)
                .itemIf(false, "Oculto", () -> menuCalls[0]++));
        require(menuBar.getMenus().size() == 1 && menuBar.getMenus().get(0).getItems().size() == 1,
                "MenuBar must preserve the desktop menu/item contract");
        require("Meu app".equals(menuBar.getTitle()) && "Área principal".equals(menuBar.getSubtitle())
                        && "#112233".equals(menuBar.getBackgroundColor())
                        && "#FFFFFF".equals(menuBar.getTextColor()),
                "MenuBar must preserve native toolbar presentation");
        require(menuBar.props() == menuBarProps
                        && java.util.Arrays.equals(menuBar.props().getPadding(), new int[] {1, 2, 3, 4})
                        && java.util.Arrays.equals(MenuBar.of().props().getPadding(), new int[] {0, 0, 0, 0}),
                "MenuBar padding must be explicit and default to edge alignment");
        MenuItem menuAction = menuBar.getMenus().get(0).getItems().get(0);
        menuAction.run();
        require(menuCalls[0] == 1 && "Novo".equals(menuAction.getTitle()),
                "Native menu command must run its declared action");
        Menu directAction = new Menu("Atualizar", () -> menuCalls[0]++);
        require(directAction.hasAction() && directAction.getItems().isEmpty(),
                "A direct Menu action must remain a leaf command");
        directAction.run();
        require(menuCalls[0] == 2, "A direct Menu action must run its callback");
        try {
            directAction.item("Inválido", () -> {});
            throw new AssertionError("A direct Menu action must reject nested items");
        } catch (IllegalStateException expected) { }
        FakeBridge welcomeBridge = new FakeBridge();
        try (Context ignored = MegalodonteApp.launch(welcomeBridge, Map.of(), WelcomeAppTest::runOriginalMain)) {
            require(welcomeBridge.root instanceof Container, "Original client must render Container");
            Container container = (Container) welcomeBridge.root;
            Text hello = (Text) container.children().get(0);
            require(container.props().getPadding() == 20 && hello.props().getFontSize() == 50
                && "Hello World".equals(hello.value()), "Original props/content must survive mounting");
        }
        FakeBridge bridge = new FakeBridge();
        CounterScreen screen = new CounterScreen();
        Context app = MegalodonteApp.launch(bridge, Map.of(),
            () -> MegalodonteApp.run(context -> context.useView(screen)));
        require("Cliques: 0".equals(bridge.texts.get(screen.text.bridgeId())) && screen.mounts == 1,
            "State binding and lifecycle must be automatic");
        bridge.click(screen.button); bridge.click(screen.button);
        require(screen.clicks.get() == 2 && "Cliques: 2".equals(bridge.texts.get(screen.text.bridgeId())),
            "Client onClick/State.map must update text without commands or ids");
        bridge.events.accept(new NativeBridge.Event("unknown", "click"));
        bridge.events.accept(new NativeBridge.Event(screen.button.bridgeId(), "unknown"));
        require(screen.clicks.get() == 2, "Unknown events must be ignored");
        Map<String, String> saved = app.saveState();
        app.close(); app.close();
        bridge.click(screen.button);
        screen.clicks.set(3);
        require(bridge.closeCount == 1 && screen.destroys == 1
            && "Cliques: 2".equals(bridge.texts.get(screen.text.bridgeId())), "Close must stop events/bindings once");
        FakeBridge restoredBridge = new FakeBridge();
        CounterScreen restored = new CounterScreen();
        Context restoredApp = MegalodonteApp.launch(restoredBridge, saved,
            () -> MegalodonteApp.run(context -> context.useView(restored)));
        require("Cliques: 2".equals(restoredBridge.texts.get(restored.text.bridgeId())),
            "State must be restored before render");
        Consumer<NativeBridge.Event> oldEvents = restoredBridge.events;
        CounterScreen replacement = new CounterScreen();
        restoredApp.useView(replacement);
        oldEvents.accept(new NativeBridge.Event(restored.button.bridgeId(), "click"));
        restored.clicks.set(9);
        require(restored.destroys == 1 && replacement.mounts == 1
            && "Cliques: 0".equals(restoredBridge.texts.get(replacement.text.bridgeId())),
            "Replacing a screen must dispose the old runtime/bindings");
        restoredBridge.click(replacement.button);
        require(replacement.clicks.get() == 1, "Replacement must receive events");
        restoredApp.close();
        Text reused = new Text("reused");
        try {
            new BridgeRuntime(new FakeBridge(), new Container().children(reused, reused));
            throw new AssertionError("Expected duplicate instance validation");
        } catch (IllegalArgumentException expected) { }
        try {
            MegalodonteApp.run(context -> {});
            throw new AssertionError("Expected platform host validation");
        } catch (IllegalStateException expected) { }
        FakeBridge failedBridge = new FakeBridge();
        try {
            MegalodonteApp.launch(failedBridge, Map.of(), () -> {});
            throw new AssertionError("Expected missing view validation");
        } catch (IllegalStateException expected) { }
        require(failedBridge.closeCount == 1, "Failed bootstrap must dispose host");
        State<Boolean> checked = State.of(false);
        State<Boolean> switched = State.of(false);
        State<Integer> progress = State.of(10);
        megalodonte.components.Checkbox checkbox = new megalodonte.components.Checkbox("Checked", checked);
        int[] switchChanges = {0};
        megalodonte.components.Switch toggle = new megalodonte.components.Switch("Notifications", switched)
            .onCheckedChange(value -> switchChanges[0]++);
        megalodonte.components.ProgressBar bar = new megalodonte.components.ProgressBar(progress);
        FakeBridge controls = new FakeBridge();
        BridgeRuntime controlRuntime = new BridgeRuntime(controls, new Container().children(checkbox, toggle, bar));
        controls.events.accept(new NativeBridge.Event(checkbox.bridgeId(), "change", true));
        controls.events.accept(new NativeBridge.Event(toggle.bridgeId(), "change", true));
        progress.set(65);
        require(checked.get() && switched.get() && switchChanges[0] == 1
                && Integer.valueOf(65).equals(controls.values.get(bar.bridgeId())),
            "Control bindings must be bidirectional/reactive");
        controlRuntime.close();
        progress.set(99);
        require(Integer.valueOf(65).equals(controls.values.get(bar.bridgeId())), "Controls must detach on disposal");
        // A checkbox whose own state change removes it from its list: the same State.set that
        // unmounts the card still reaches the checkbox binding, which must not touch the old id.
        megalodonte.ListState<String> selected = megalodonte.ListState.of(java.util.List.of("A"));
        State<Boolean> selectedA = State.of(true);
        selectedA.observe(value -> { if (!value) selected.remove("A"); });
        megalodonte.components.Checkbox[] rendered = new megalodonte.components.Checkbox[1];
        FakeBridge listBridge = new FakeBridge();
        new BridgeRuntime(listBridge, new megalodonte.components.layout_components.Column()
                .items(selected, item -> rendered[0] = new megalodonte.components.Checkbox(item, selectedA)));
        listBridge.events.accept(new NativeBridge.Event(rendered[0].bridgeId(), "change", false));
        require(selected.isEmpty() && Boolean.TRUE.equals(listBridge.values.get(rendered[0].bridgeId())),
            "A component unmounted during a state change must not receive that change");
        // Same case with the checkbox inside its own reactive list (a label that follows the
        // state): the inner list is unmounted with the card and must not be refreshed.
        megalodonte.ListState<String> marked = megalodonte.ListState.of(java.util.List.of("B"));
        State<Boolean> markedB = State.of(true);
        markedB.observe(value -> { if (!value) marked.remove("B"); });
        megalodonte.components.Checkbox[] labelled = new megalodonte.components.Checkbox[1];
        FakeBridge nestedBridge = new FakeBridge();
        new BridgeRuntime(nestedBridge, new megalodonte.components.layout_components.Column()
                .items(marked, item -> new megalodonte.components.layout_components.Column()
                        .items(markedB.map(java.util.List::of), on ->
                                labelled[0] = new megalodonte.components.Checkbox(on ? "Remove" : "Select", markedB))));
        nestedBridge.events.accept(new NativeBridge.Event(labelled[0].bridgeId(), "change", false));
        require(marked.isEmpty() && nestedBridge.lists.size() == 1,
            "A reactive list unmounted during a state change must not be refreshed");
        FakeBridge routeBridge = new FakeBridge();
        try (Context ignored = MegalodonteApp.launch(routeBridge, Map.of(), () ->
                MegalodonteApp.run(context -> {
                    var router = new megalodonte.application.AndroidRouter(context)
                            .route("/list", () -> () -> new Text("List"))
                            .route("/form", () -> () -> new Text("Form"));
                    router.start("/list");
                    require("List".equals(((Text) routeBridge.root).value()), "Initial route must mount");
                    router.navigate("/form");
                    require("Form".equals(((Text) routeBridge.root).value()), "Navigation must mount the destination");
                    require(router.back() && "List".equals(((Text) routeBridge.root).value()), "Back must restore the previous route");
                    require(!router.back(), "Back at the entry route must return false");
                }))) { }
        FakeBridge v5Bridge = new FakeBridge();
        java.util.List<Boolean> backStates = new java.util.ArrayList<>();
        try (Context ignored = MegalodonteApp.launch(v5Bridge, Map.of(), () ->
                MegalodonteApp.run(context -> {
                    context.onBackAvailabilityChanged(backStates::add);
                    var table = new megalodonte.base.route.RouteTable(java.util.Set.of(
                            new megalodonte.base.route.Route("HOME", ctx -> () -> new Text("Home")),
                            new megalodonte.base.route.Route("DETAILS/${id}",
                                    ctx -> () -> new Text("Details " + ctx.getParams().get("id"))),
                            new megalodonte.base.route.Route("SYNC", ctx -> () -> new Text("Sync"),
                                    new megalodonte.base.route.RouteProps("Sincronizar"))
                    ), "HOME");
                    var router = new megalodonte.router.Router(table);
                    context.useRouter(router).start();
                    require("Home".equals(((Text) v5Bridge.root).value()), "v5 router must mount the entrypoint");
                    router.navigate("DETAILS/42");
                    require("Details 42".equals(((Text) v5Bridge.root).value()), "Route params must reach the screen");
                    require(context.handleBack() && "Home".equals(((Text) v5Bridge.root).value()),
                            "System Back must return to the previous route");
                    router.navigate("DETAILS/7");
                    router.navigateAndCloseOthers("SYNC");
                    require("Sync".equals(((Text) v5Bridge.root).value()) && !router.canGoBack() && !context.handleBack(),
                            "navigateAndCloseOthers must clear the back stack");
                    boolean missing = false;
                    try { router.navigate("NOPE"); } catch (megalodonte.base.route.RouteNotFoundException expected) { missing = true; }
                    require(missing && "SYNC".equals(router.currentPath()), "Unknown routes must fail without navigating");
                }))) { }
        require(backStates.equals(java.util.List.of(false, false, true, false, true, false)),
                "Host must learn when Back gains or loses a destination: " + backStates);
        final class LiveScreen implements ScreenComponent {
            final String name; int renders, mounts, hides, shows, destroys;
            final State<Integer> position = State.of(0);
            LiveScreen(String name) { this.name = name; }
            @Override public Component render() { renders++; return new Text(name); }
            @Override public void onMount() { mounts++; }
            @Override public void onHide() { hides++; }
            @Override public void onShow() { shows++; }
            @Override public void onDestroy() { destroys++; }
        }
        java.util.List<LiveScreen> created = new java.util.ArrayList<>();
        FakeBridge liveBridge = new FakeBridge();
        try (Context ignored = MegalodonteApp.launch(liveBridge, Map.of(), () ->
                MegalodonteApp.run(context -> {
                    java.util.function.Function<String, megalodonte.base.route.ScreenFactory> factory = name -> ctx -> {
                        LiveScreen live = new LiveScreen(name); created.add(live); return live; };
                    var router = new megalodonte.router.Router(new megalodonte.base.route.RouteTable(java.util.Set.of(
                            new megalodonte.base.route.Route("HOME", factory.apply("Home")),
                            new megalodonte.base.route.Route("SYNC", factory.apply("Sync")),
                            new megalodonte.base.route.Route("SETTINGS", factory.apply("Settings"))), "HOME"));
                    context.useRouter(router).start();
                    LiveScreen home = created.get(0);
                    home.position.set(480);
                    router.navigate("SYNC");
                    require(home.hides == 1 && home.destroys == 0, "navigate must keep the previous screen alive");
                    require(router.back() && created.size() == 2 && "Home".equals(((Text) liveBridge.root).value()),
                            "Back must show the same instance, not a new one");
                    require(home.mounts == 1 && home.shows == 1 && home.renders == 2 && home.position.get() == 480,
                            "A kept screen re-renders with its state and gets onShow, not onMount");
                    require(created.get(1).destroys == 1, "The screen left by Back must be destroyed");
                    router.navigate("SYNC");
                    router.navigate("SETTINGS");
                    require(router.backTo("HOME") && "HOME".equals(router.currentPath()) && !router.canGoBack(),
                            "backTo must return to the kept route");
                    require(created.get(2).destroys == 1 && created.get(3).destroys == 1 && home.shows == 2,
                            "backTo must destroy the screens above the target");
                    require(!router.backTo("SYNC"), "backTo must fail for a route not on the stack");
                    router.navigate("SYNC");
                    router.navigateAndCloseOthers("SETTINGS");
                    require(home.destroys == 1, "navigateAndCloseOthers must destroy the kept screens");
                }))) { }
        require(created.get(created.size() - 1).destroys == 1, "Closing the app must destroy the visible screen");
        System.out.println("Bridge, lifecycle and unchanged desktop welcome client tests passed");
    }
}
