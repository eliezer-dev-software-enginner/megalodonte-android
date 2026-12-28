package megalodonte.android.core;

import megalodonte.base.Haptics;
import megalodonte.base.components.Component;
import megalodonte.base.components.Ref;
import megalodonte.components.Button;
import megalodonte.components.Text;
import megalodonte.components.Switch;
import megalodonte.components.Swipeable;
import megalodonte.components.ResourceIcon;
import megalodonte.components.DatePicker;
import megalodonte.components.Image;
import java.time.LocalDate;
import megalodonte.components.inputs.Input;
import megalodonte.props.InputProps;
import megalodonte.props.ButtonProps;
import megalodonte.props.ImageProps;
import megalodonte.props.RowProps;
import megalodonte.props.ColumnProps;
import megalodonte.props.ContainerProps;
import megalodonte.props.TextProps;
import megalodonte.base.state.State;

/** Component-level contracts; runs without Android or a test framework. */
public final class ComponentContractTest {

    static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        Ref<Button> buttonRef = new Ref<>();
        require(buttonRef instanceof megalodonte.contracts.RefContract<?>, "Ref must implement the shared contract");
        require(buttonRef.current() == null, "A Ref starts empty");

        Button button = new Button("Salvar");
        megalodonte.base.state.State<Boolean> modalOpen = megalodonte.base.state.State.of(true);
        megalodonte.components.Modal modal = new megalodonte.components.Modal(modalOpen, new Text("Confirma?"));
        require(modal.children().equals(java.util.List.of(modal.content())), "Modal must expose its content to the runtime");
        modal.dismiss();
        require(!modalOpen.get(), "Dismissing a Modal must close it through its state");
        int[] refreshes = {0};
        megalodonte.components.PullToRefresh pull = new megalodonte.components.PullToRefresh(
                megalodonte.base.state.State.of(false), () -> refreshes[0]++, new Text("Lista"));
        require(pull.children().equals(java.util.List.of(pull.content())), "PullToRefresh must expose its content to the runtime");
        pull.refresh();
        require(refreshes[0] == 1 && !pull.refreshing().get(), "A pull must run the callback and leave the state to the caller");
        boolean[] longPressHandled = {true};
        require(!button.hasLongPress() && !button.dispatchLongPress(),
                "Button without onLongPress must leave the long press to the normal tap");
        button.onLongPress(() -> longPressHandled[0]);
        require(button.hasLongPress() && button.dispatchLongPress(), "Button must run its long-press action");
        longPressHandled[0] = false;
        require(!button.dispatchLongPress(), "Button must report a long press its action refused");
        require(button instanceof megalodonte.contracts.ComponentContract<?>, "Component must implement the shared contract");
        Component returned = button.ref(buttonRef);
        require(returned == button, "ref must return the same component for chaining");
        require(buttonRef.current() == button, "ref must expose the bound component");
        ResourceIcon saveIcon = new ResourceIcon("android:drawable/ic_menu_save", "Save", 20);
        require(button.icon(saveIcon).accessibleLabel("Save order") == button
                        && button.icon() == saveIcon
                        && "Save order".equals(button.accessibleLabel()),
                "Button must retain its native icon and optional accessible label");
        require("android:drawable/ic_menu_save".equals(saveIcon.resource()) && saveIcon.size() == 20,
                "ResourceIcon must retain its Android resource and size");
        Image logo = new Image("logo.png");
        require("logo.png".equals(logo.source.get()) && logo.width == 100 && logo.height == 100
                        && logo.description.isEmpty(),
                "A fixed image path must use default sizing and be decorative by default");
        Image accessibleLogo = new Image("logo.png", "Logo", new ImageProps().size(48));
        require("Logo".equals(accessibleLogo.description) && accessibleLogo.width == 48
                        && accessibleLogo.height == 48,
                "A fixed image path must accept a description and custom sizing");
        Image sizedLogo = new Image("logo.png", "Logo", 64, 32);
        require(sizedLogo.width == 64 && sizedLogo.height == 32,
                "A fixed image path must accept explicit width and height");
        State<String> changingSource = State.of("first.png");
        Image changingLogo = new Image(changingSource, "Changing logo", 32, 32);
        changingSource.set("second.png");
        require(changingLogo.source == changingSource && "second.png".equals(changingLogo.source.get()),
                "Reactive image sources must keep the caller-owned state");
        State<LocalDate> deliveryDate = State.of(LocalDate.of(2026, 12, 1));
        DatePicker delivery = DatePicker.localDate(deliveryDate);
        require(delivery.props.getValueState() == deliveryDate
                        && "2026-12-01".equals(delivery.state.get()),
                "DatePicker.localDate must retain the caller-owned state");

        Text seed = new Text("Inicial");
        Ref<Text> seeded = new Ref<>(seed);
        require(seeded.current() == seed, "A Ref can start with a component");

        Text replacement = new Text("Substituto");
        seeded.setCurrent(replacement);
        require(seeded.current() == replacement, "setCurrent must replace the component");

        State<Integer> size = State.of(18);
        TextProps textProps = new TextProps().fontSize(size);
        require(textProps.getFontSizeState() == size, "Text must expose reactive font size");
        size.set(24);
        require(textProps.getFontSizeState().get() == 24, "Text must retain the live font size state");
        textProps.fontSize(16);
        require(textProps.getFontSizeState() == null && textProps.getFontSize() == 16,
                "A static font size must replace the reactive binding");
        State<String> color = State.of("#112233");
        State<String> weight = State.of("bold");
        textProps.textColor(color).fontWeight(weight).fontFamily("sans-serif")
                .tone(megalodonte.props.TextTone.SECONDARY);
        require(textProps instanceof megalodonte.contracts.TextPropsContract<?>,
                "Android text props must implement the shared contract");
        require(textProps.getTextColorState() == color && textProps.getFontWeightState() == weight,
                "Reactive text style states must remain observable");
        require("sans-serif".equals(textProps.getFontFamily()), "Font family must remain available to the renderer");
        require(textProps.getTone() == megalodonte.props.TextTone.SECONDARY,
                "Text tone must use the shared theme role");

        State<String> buttonBackground = State.of("#123456");
        ButtonProps buttonProps = new ButtonProps().bgColor(buttonBackground).outlined().iconOnRight();
        require(buttonProps instanceof megalodonte.contracts.ButtonPropsContract<?>,
                "Android button props must implement the shared contract");
        require(buttonProps.getBgColorState() == buttonBackground,
                "Button background must retain the reactive state");
        require(buttonProps.isIconOnRight(), "Button must retain right-side icon placement");
        State<String> buttonBorder = State.of("#0B4B91");
        ButtonProps borderProps = new ButtonProps().borderColor("#CBD5E1").borderColor(buttonBorder);
        require(borderProps.getBorderColorState() == buttonBorder, "Button border must retain the reactive state");
        require("#0B4B91".equals(borderProps.resolveBorderColor(megalodonte.base.theme.ThemeManager.theme())),
                "A bound border color must win over the fixed one");
        buttonBorder.set("#E2E8F0");
        require("#E2E8F0".equals(borderProps.resolveBorderColor(megalodonte.base.theme.ThemeManager.theme())),
                "The border color must follow the state");
        buttonBorder.set(null);
        require("#CBD5E1".equals(borderProps.resolveBorderColor(megalodonte.base.theme.ThemeManager.theme())),
                "A null bound border must fall back to the fixed color");
        State<Integer> buttonSize = State.of(16);
        State<String> buttonColor = State.of("#ABCDEF");
        require(buttonProps.fontSize(buttonSize).textColor(buttonColor).bold().fontFamily("sans-serif")
                        == buttonProps && buttonProps.resolveFontSize() == 16,
                "Button text props must remain fluent and resolve reactive values");
        buttonSize.set(20);
        require(buttonProps.resolveFontSize() == 20
                        && "#ABCDEF".equals(buttonProps.resolveTextColor(megalodonte.base.theme.ThemeManager.theme())),
                "Button appearance must follow its reactive text states");

        ImageProps imageProps = new ImageProps().size(48).preserveRatio(false);
        require(imageProps instanceof megalodonte.contracts.ImagePropsContract<?>,
                "Android image props must implement the shared contract");
        require(imageProps.getWidth() == 48 && imageProps.getHeight() == 48 && !imageProps.isPreserveRatio(),
                "Image sizing and aspect behavior must be available to the renderer");

        int[] layoutClicks = {0};
        RowProps rowProps = new RowProps().spacingOf(8).paddingAll(4)
                .centerHorizontally().onClick(() -> layoutClicks[0]++);
        require(rowProps instanceof megalodonte.contracts.RowPropsContract<?>,
                "Row props must implement the shared contract");
        require(rowProps.getSpacing() == 8 && rowProps.getPadding() == 4,
                "Row spacing and padding must be retained");
        rowProps.getOnClick().run();
        require(layoutClicks[0] == 1, "Layout callback must be retained");
        rowProps.rightHorizontally().bottomVertically().minWidth(80).maxWidth(240).maxHeight(160);
        require(rowProps.getHorizontalAlignment() == megalodonte.props.LayoutProps.HorizontalAlignment.END
                        && rowProps.getVerticalAlignment() == megalodonte.props.LayoutProps.VerticalAlignment.BOTTOM
                        && rowProps.getMinWidth() == 80 && rowProps.getMaxWidth() == 240
                        && rowProps.getMaxHeight() == 160,
                "Row alignment must retain the last requested gravity");
        require(new ColumnProps() instanceof megalodonte.contracts.ColumnPropsContract<?>,
                "Column props must implement the shared contract");
        ContainerProps containerProps = new ContainerProps().themeSurface().bgImage("/background.png").fillWidth();
        require(containerProps instanceof megalodonte.contracts.ContainerPropsContract<?>
                        && containerProps.isThemeSurface()
                        && containerProps.getWidth() == -1
                        && "/background.png".equals(containerProps.getBgImage()),
                "Container theme, image and fill width props must implement the shared contract");

        InputProps inputProps = new InputProps()
                .label("Username")
                .outlined()
                .imeAction(InputProps.ImeAction.NEXT)
                .tone(megalodonte.props.TextTone.SECONDARY)
                .bgColor("#112233").borderColor("#445566")
                .borderWidth(2).borderRadius(6).paddingAll(4)
                .maxWidth(240).minHeight(48).maxHeight(160);
        require(inputProps.getVariant() == InputProps.Variant.OUTLINED
                        && inputProps.getImeAction() == InputProps.ImeAction.NEXT
                        && "Username".equals(inputProps.getLabel()),
                "InputProps must expose platform-neutral Material and IME options");
        require(inputProps.getTone() == megalodonte.props.TextTone.SECONDARY
                        && inputProps.getMaxWidth() == 240 && inputProps.getMinHeight() == 48
                        && inputProps.getMaxHeight() == 160 && inputProps.getPadding()[0] == 4,
                "Input styling and size limits must remain available to the native renderer");
        State<String> inputColor = State.of("#778899");
        require(inputProps.textColor(inputColor).paddingLeft(12) == inputProps
                        && inputProps.getTextColorState() == inputColor
                        && inputProps.getPadding()[3] == 12,
                "Reactive text styling must remain fluent for InputProps");
        megalodonte.props.CheckboxProps checkboxProps = new megalodonte.props.CheckboxProps();
        require(checkboxProps.fontSize(size).textColor(color).bold() == checkboxProps,
                "Checkbox text props must retain their fluent subtype");
        megalodonte.props.SelectProps selectProps = new megalodonte.props.SelectProps()
                .searchable().tone(megalodonte.props.TextTone.SECONDARY)
                .borderWidth(2).paddingAll(6).maxWidth(280).fontSize(size);
        require(selectProps instanceof megalodonte.contracts.SelectPropsContract<?>
                        && selectProps.isSearchable() && selectProps.getMaxWidth() == 280
                        && selectProps.getPadding()[0] == 6,
                "Searchable Select props must keep the shared fluent API");
        megalodonte.components.Select select = new megalodonte.components.Select(
                State.of("One"), java.util.List.of("One", "Two"), selectProps);
        require(select.props == selectProps, "Select must retain its native appearance props");
        State<java.time.LocalDate> selectedDate = State.of(java.time.LocalDate.of(2026, 11, 30));
        megalodonte.props.DatePickerProps dateProps = new megalodonte.props.DatePickerProps()
                .pattern("dd/MM/yyyy", java.util.Locale.forLanguageTag("pt-BR"))
                .value(selectedDate).editable(true).paddingAll(8).width(180);
        require(dateProps instanceof megalodonte.contracts.DatePickerPropsContract<?>
                        && dateProps.getValueState() == selectedDate
                        && "30/11/2026".equals(dateProps.getFormatter().format(selectedDate.get()))
                        && dateProps.getPadding()[0] == 8,
                "DatePicker props must retain formatting, value and native dimensions");
        megalodonte.props.CardProps cardProps = new megalodonte.props.CardProps()
                .fillWidth().height(80).bgColor("#FFFFFF").borderRadius(12).paddingAll(8);
        megalodonte.components.Card card = new megalodonte.components.Card(new Text("Card"), cardProps);
        require(cardProps instanceof megalodonte.contracts.CardPropsContract<?>
                        && card.props() == cardProps && card.children().size() == 1
                        && cardProps.hasFillWidth() && cardProps.hasFixedHeight(),
                "Native Card must retain its shared props and one child");
        require(new megalodonte.props.CardProps().getElevation() == 4
                        && new megalodonte.props.CardProps().elevation(0).getElevation() == 0,
                "Card elevation defaults to 4 and accepts a flat card");
        java.util.List<java.util.function.Supplier<megalodonte.props.DashedBorder<?>>> bordered = java.util.List.of(
                megalodonte.props.CardProps::new, megalodonte.props.ButtonProps::new, megalodonte.props.InputProps::new,
                megalodonte.props.SelectProps::new, megalodonte.props.DatePickerProps::new, megalodonte.props.ShapeProps::new,
                megalodonte.props.SimpleTableProps::new, megalodonte.props.CanvaProps::new);
        for (var create : bordered) {
            megalodonte.props.DashedBorder<?> plain = create.get();
            megalodonte.props.DashedBorder<?> dashed = create.get();
            require(dashed.borderDashed(3, 2) == dashed && !plain.isBorderDashed() && dashed.isBorderDashed()
                            && dashed.getBorderDash() == 3 && dashed.getBorderGap() == 2
                            && create.get().borderDashed() instanceof megalodonte.props.DashedBorder<?> d && d.getBorderDash() == 4,
                    plain.getClass().getSimpleName() + " must keep the dashed border lengths for the native renderer");
            boolean rejected = false;
            try { create.get().borderDashed(0, 2); } catch (IllegalArgumentException expected) { rejected = true; }
            require(rejected, plain.getClass().getSimpleName() + " must reject a non-positive dash");
        }
        megalodonte.props.CardProps gradientCard = new megalodonte.props.CardProps()
                .bgGradient("#07529B", "#00345F").borderRadius(0, 0, 24, 24);
        require(gradientCard instanceof megalodonte.contracts.GradientBackgroundContract<?>
                        && gradientCard.getBgGradient().colors().size() == 2
                        && gradientCard.getBgGradient().angle() == 0
                        && gradientCard.hasCornerRadii() && gradientCard.getCornerRadii()[2] == 24
                        && gradientCard.getCornerRadii()[0] == 0,
                "Card must retain a gradient background and per-corner radii");
        megalodonte.props.ButtonProps gradientButton = new megalodonte.props.ButtonProps().bgGradient(270, "#07529B", "#00345F");
        require(gradientButton.resolveBackgroundGradient().angle() == 270
                        && gradientButton.outlined().resolveBackgroundGradient() == null,
                "Button gradient must only paint the FILLED style");
        require(new megalodonte.props.ContainerProps().bgGradient("#FFFFFF", "#EEEEEE").hasBgGradient(),
                "Container must retain its gradient background");
        megalodonte.props.ShapeProps shapeProps = new megalodonte.props.ShapeProps().bgColor("#EEF2F7").borderRadius(14);
        megalodonte.components.Square square = new megalodonte.components.Square(56, shapeProps);
        megalodonte.components.Circle circle = new megalodonte.components.Circle(40);
        megalodonte.components.layout_components.Stack iconStack =
                new megalodonte.components.layout_components.Stack().children(square, new Text("icon"));
        require(shapeProps instanceof megalodonte.contracts.ShapePropsContract<?>
                        && square.size() == 56 && square.props().getBorderRadius() == 14
                        && circle.diameter() == 40 && circle.props().getBgColor() == null
                        && !iconStack.isAlignTopLeft() && iconStack.alignTopLeft().isAlignTopLeft(),
                "Shapes must keep size and props; Stack centers children unless aligned top-left");
        int[] sides = new megalodonte.props.ColumnProps().paddingAll(20).paddingTop(0).paddingLeft(8).paddingRight(8).getPaddingSides();
        require(sides[0] == 0 && sides[1] == 8 && sides[2] == 20 && sides[3] == 8,
                "Layout padding per side must fall back to paddingAll");
        megalodonte.base.state.State<Integer> scrollPosition = megalodonte.base.state.State.of(120);
        megalodonte.components.Scroll scroll = new megalodonte.components.Scroll(new Text("long")).scrollY(scrollPosition);
        require(scroll.scrollYState() == scrollPosition && new megalodonte.components.Scroll(new Text("x")).scrollYState() == null,
                "Scroll must keep its optional position state");
        int[] taps = {0};
        megalodonte.components.Clickable clickable =
                new megalodonte.components.Clickable(new Text("Tap")).onClick(() -> taps[0]++);
        clickable.performClick();
        clickable.setEnabled(false);
        clickable.performClick();
        require(clickable instanceof megalodonte.contracts.ClickableContract<?, ?>
                        && taps[0] == 1 && clickable.children().size() == 1 && !clickable.isEnabled(),
                "Clickable must keep one child, its callback and its enabled state");
        megalodonte.props.CanvaProps canvaProps = new megalodonte.props.CanvaProps()
                .width(200).height(120).borderColor("#445566").borderWidth(2);
        megalodonte.components.layout_components.Canva canva =
                new megalodonte.components.layout_components.Canva(canvaProps)
                .child(new Text("Placed"), 20, 12);
        require(canvaProps instanceof megalodonte.contracts.CanvaPropsContract<?>
                        && canva.placements().size() == 1
                        && canva.placements().get(0).x() == 20,
                "Canva must preserve the native child's absolute placement");
        megalodonte.props.FlowRowProps flowProps = new megalodonte.props.FlowRowProps()
                .spacingOf(8).verticalSpacing(12).fillWidth().centerHorizontally();
        megalodonte.components.layout_components.FlowRow flow =
                new megalodonte.components.layout_components.FlowRow(flowProps)
                .children(new Text("One"), new Text("Two"));
        require(flowProps instanceof megalodonte.contracts.FlowRowPropsContract<?>
                        && flow.children().size() == 2 && flowProps.getVerticalSpacing() == 12
                        && flowProps.hasFillWidth(),
                "FlowRow must retain wrapping spacing and children");
        megalodonte.props.GridFlowProps gridProps = new megalodonte.props.GridFlowProps()
                .tileSize(100, 60).spacingOf(6).minWidth(100).centerHorizontally();
        megalodonte.components.GridFlow grid = new megalodonte.components.GridFlow(gridProps)
                .child(new Text("One")).child(new Text("Two"));
        require(gridProps instanceof megalodonte.contracts.GridFlowPropsContract<?>
                        && grid.children().size() == 2 && gridProps.getTileWidth() == 100
                        && gridProps.getSpacingHorizontal() == 6,
                "GridFlow must retain fixed cell props and children");
        megalodonte.props.SimpleTableProps tableProps = new megalodonte.props.SimpleTableProps()
                .maxWidth(640).maxHeight(480).striped(true)
                .headerBgColor("#112233").rowEvenColor("#FFFFFF")
                .selectionColor("#445566").separatorColor("#778899").headerHeight(44);
        State<java.util.List<String>> tableData = State.of(java.util.List.of("One", "Two", "Three"));
        megalodonte.components.SimpleTable<String> table = new megalodonte.components.SimpleTable<String>(tableProps)
                .fromData(tableData).paginate(2);
        table.header().columns().column("Value", value -> value).build();
        require(tableProps instanceof megalodonte.contracts.SimpleTablePropsContract<?>
                        && table.columns().size() == 1 && table.visibleItems().size() == 2
                        && table.totalPages() == 2 && tableProps.getHeaderHeight() == 44,
                "SimpleTable must retain columns, pagination and all appearance props");

        int[] keyboardCalls = {0};
        int[] defaultCalls = {0};
        Input input = new Input("").onKeyboardAction(performDefaultAction -> {
            keyboardCalls[0]++;
            performDefaultAction.run();
        });
        input.dispatchKeyboardAction(() -> defaultCalls[0]++);
        require(keyboardCalls[0] == 1 && defaultCalls[0] == 1,
                "KeyboardActionHandler must choose when to invoke the native default action");

        Input inputWithoutHandler = new Input("");
        inputWithoutHandler.dispatchKeyboardAction(() -> defaultCalls[0]++);
        require(defaultCalls[0] == 2,
                "Input must preserve the native IME behavior when no custom handler is installed");

        ResourceIcon searchIcon = new ResourceIcon("android:drawable/ic_menu_search", "Search", 20);
        Input searchInput = new Input("");
        require(searchInput.icon() == null && searchInput.icon(searchIcon) == searchInput
                        && searchInput.icon() == searchIcon,
                "Input must start without an icon and keep the native icon set fluently");

        var enabled = megalodonte.base.state.State.of(false);
        Switch toggle = new Switch("Notifications", enabled);
        require("Notifications".equals(toggle.accessibleLabel()) && toggle.state() == enabled,
                "Switch must preserve its accessible label and boolean state");
        try {
            new Switch(" ", enabled);
            throw new AssertionError("Switch must reject a blank accessible label");
        } catch (IllegalArgumentException expected) { }
        int[] switchChanges = {0};
        toggle.onCheckedChange(value -> switchChanges[0] += value ? 1 : 10);
        toggle.dispatchChange(true);
        require(enabled.get() && switchChanges[0] == 1,
                "Switch must update state before invoking onCheckedChange");
        enabled.set(false);
        require(switchChanges[0] == 1,
                "Programmatic Switch state changes must not invoke onCheckedChange");

        require(Swipeable.dragOffset(0, 48) == 0, "A swipe without movement must not move the content");
        float previousOffset = 0;
        for (float distance : new float[] {10, 48, 200, 2000}) {
            float offset = Swipeable.dragOffset(distance, 48);
            require(offset > previousOffset && offset < distance && offset < 72,
                    "The swiped content must follow the finger without leaving its place");
            require(Swipeable.dragOffset(-distance, 48) == -offset, "Swipe displacement must be symmetric");
            previousOffset = offset;
        }

        var vibrations = new java.util.ArrayList<Haptics.Type>();
        java.util.function.Consumer<Haptics.Type> device = vibrations::add;
        Haptics.perform(Haptics.Type.CONFIRM);
        Haptics.attach(device);
        Haptics.tap();
        require(vibrations.isEmpty(), "Taps must not vibrate unless the application asks for it");
        Haptics.onTaps(true);
        Haptics.tap();
        Haptics.onTaps(false);
        Haptics.perform(Haptics.Type.REJECT);
        require(vibrations.equals(java.util.List.of(Haptics.Type.TAP, Haptics.Type.REJECT)),
                "onTaps must control taps only; perform must always vibrate");
        Haptics.detach(ignored -> { });
        Haptics.perform(Haptics.Type.TAP);
        Haptics.detach(device);
        Haptics.perform(Haptics.Type.TAP);
        require(vibrations.size() == 3, "Only the current host can be detached");

        System.out.println("Component contract tests passed");
    }
}
