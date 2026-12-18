package megalodonte.android.bridge;

import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Looper;
import android.graphics.Color;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.view.View;
import android.view.ViewGroup;
import android.view.ContextThemeWrapper;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.CheckBox;
import android.widget.ScrollView;
import android.widget.HorizontalScrollView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toolbar;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.AdapterView;
import android.app.DatePickerDialog;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import android.text.TextWatcher;
import android.text.Editable;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.net.Uri;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.HashSet;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import java.io.InputStream;
import java.util.Set;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import megalodonte.android.core.NativeBridge;
import megalodonte.base.components.Component;
import megalodonte.base.theme.ThemeManager;
import megalodonte.base.theme.ThemeInterface;
import megalodonte.common_platform.ButtonVariant;
import megalodonte.components.Text;
import megalodonte.components.Button;
import megalodonte.components.CircleIndicator;
import megalodonte.components.layout_components.LinearComponent;
import megalodonte.components.layout_components.Stack;
import megalodonte.components.layout_components.Row;
import megalodonte.components.layout_components.Canva;
import megalodonte.components.layout_components.FlowRow;
import megalodonte.components.inputs.Input;
import megalodonte.components.Checkbox;
import megalodonte.components.Switch;
import megalodonte.components.ProgressBar;
import megalodonte.components.Scroll;
import megalodonte.components.Select;
import megalodonte.components.DatePicker;
import megalodonte.components.Card;
import megalodonte.components.Clickable;
import megalodonte.components.Circle;
import megalodonte.components.Rectangle;
import megalodonte.components.Square;
import megalodonte.components.Swipeable;
import megalodonte.props.ShapeProps;
import megalodonte.components.GridFlow;
import megalodonte.components.SimpleTable;
import megalodonte.components.Image;
import megalodonte.components.MenuBar;
import megalodonte.components.ResourceIcon;
import megalodonte.props.ButtonProps;
import megalodonte.props.InputProps;
import megalodonte.props.ContainerProps;
import megalodonte.props.SelectProps;
import megalodonte.props.DatePickerProps;
import megalodonte.props.CardProps;
import megalodonte.props.CanvaProps;
import megalodonte.props.FlowRowProps;
import megalodonte.props.GridFlowProps;
import megalodonte.props.SimpleTableProps;
import megalodonte.v2.Show;
import megalodonte.v2.ForEach;
import megalodonte.base.state.State;
import megalodonte.base.state.Subscription;
import org.json.JSONArray;
import org.json.JSONObject;
import megalodonte.base.scale.ScaleProvider;
import megalodonte.contracts.BackendContract;
import megalodonte.contracts.Capability;

/** Renders actual Android widgets. No WebView, JavaScript engine or JavaFX. */
public final class AndroidNativeBridge implements NativeBridge {
    /** One reactive list block, rendered inline inside its parent layout. */
    private static final class ListBlock {
        final LinearComponent container;
        final LinearLayout parent;
        final boolean horizontal;
        final int spacing;
        final View anchor;
        final List<Component> components = new ArrayList<>();
        final List<View> views = new ArrayList<>();
        ListBlock(LinearComponent container, LinearLayout parent, int spacing, View anchor) {
            this.container = container;
            this.parent = parent;
            this.horizontal = container instanceof Row;
            this.spacing = spacing;
            this.anchor = anchor;
        }
    }
    private final class BoundedLinearLayout extends LinearLayout {
        private final megalodonte.props.LayoutProps<?> props;
        BoundedLinearLayout(Context context, megalodonte.props.LayoutProps<?> props) {
            super(context);
            this.props = props;
            if (props.getMinWidth() >= 0) setMinimumWidth(dimension(props.getMinWidth()));
        }
        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            super.onMeasure(cap(widthSpec, props.getMaxWidth()), cap(heightSpec, props.getMaxHeight()));
        }
        private int cap(int spec, double maximum) {
            if (maximum < 0) return spec;
            int limit = dimension(maximum);
            int mode = View.MeasureSpec.getMode(spec);
            int size = View.MeasureSpec.getSize(spec);
            if (mode == View.MeasureSpec.EXACTLY && size <= limit) return spec;
            return View.MeasureSpec.makeMeasureSpec(mode == View.MeasureSpec.UNSPECIFIED
                ? limit : Math.min(size, limit), View.MeasureSpec.AT_MOST);
        }
    }
    private static final class CoverBitmapDrawable extends Drawable {
        private final Bitmap bitmap;
        private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        CoverBitmapDrawable(Bitmap bitmap) { this.bitmap = bitmap; }
        @Override public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty() || bitmap.isRecycled()) return;
            float scale = Math.max((float) bounds.width() / bitmap.getWidth(),
                (float) bounds.height() / bitmap.getHeight());
            int sourceWidth = Math.min(bitmap.getWidth(), Math.round(bounds.width() / scale));
            int sourceHeight = Math.min(bitmap.getHeight(), Math.round(bounds.height() / scale));
            int left = (bitmap.getWidth() - sourceWidth) / 2;
            int top = (bitmap.getHeight() - sourceHeight) / 2;
            canvas.drawBitmap(bitmap, new Rect(left, top, left + sourceWidth, top + sourceHeight), bounds, paint);
        }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(android.graphics.ColorFilter filter) {
            paint.setColorFilter(filter); invalidateSelf();
        }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
    private final class BoundedSpinner extends Spinner {
        private final SelectProps props;
        BoundedSpinner(Context context, SelectProps props) { super(context); this.props = props; }
        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            if (props.getMaxWidth() > 0) {
                int max = dimension(props.getMaxWidth());
                int mode = View.MeasureSpec.getMode(widthSpec);
                int width = View.MeasureSpec.getSize(widthSpec);
                if (mode == View.MeasureSpec.UNSPECIFIED || width > max)
                    widthSpec = View.MeasureSpec.makeMeasureSpec(max, View.MeasureSpec.AT_MOST);
            }
            super.onMeasure(widthSpec, heightSpec);
        }
    }
    private final class BoundedFrameLayout extends FrameLayout {
        private final CanvaProps props;
        BoundedFrameLayout(Context context, CanvaProps props) {
            super(context);
            this.props = props;
            if (props.getMinWidth() >= 0) setMinimumWidth(dimension(props.getMinWidth()));
        }
        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            super.onMeasure(cap(widthSpec, props.getMaxWidth()), cap(heightSpec, props.getMaxHeight()));
        }
        private int cap(int spec, double maximum) {
            if (maximum < 0) return spec;
            int limit = dimension(maximum);
            int mode = View.MeasureSpec.getMode(spec);
            int size = View.MeasureSpec.getSize(spec);
            if (mode == View.MeasureSpec.EXACTLY && size <= limit) return spec;
            return View.MeasureSpec.makeMeasureSpec(mode == View.MeasureSpec.UNSPECIFIED
                ? limit : Math.min(size, limit), View.MeasureSpec.AT_MOST);
        }
    }
    private final class FlowLayout extends ViewGroup {
        private final FlowRowProps props;
        FlowLayout(Context context, FlowRowProps props) { super(context); this.props = props; }
        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            int widthLimit = View.MeasureSpec.getMode(widthSpec) == View.MeasureSpec.UNSPECIFIED
                ? Integer.MAX_VALUE : View.MeasureSpec.getSize(widthSpec) - getPaddingLeft() - getPaddingRight();
            int hGap = dp(props.getSpacing());
            int vGap = Math.round((float) (props.getVerticalSpacing() * getResources().getDisplayMetrics().density));
            int rowWidth = 0, rowHeight = 0, usedWidth = 0, usedHeight = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                measureChild(child, widthSpec, heightSpec);
                int needed = (rowWidth == 0 ? 0 : hGap) + child.getMeasuredWidth();
                if (rowWidth > 0 && rowWidth + needed > widthLimit) {
                    usedWidth = Math.max(usedWidth, rowWidth);
                    usedHeight += rowHeight + vGap;
                    rowWidth = 0; rowHeight = 0; needed = child.getMeasuredWidth();
                }
                rowWidth += needed;
                rowHeight = Math.max(rowHeight, child.getMeasuredHeight());
            }
            usedWidth = Math.max(usedWidth, rowWidth);
            usedHeight += rowHeight;
            setMeasuredDimension(resolveSize(usedWidth + getPaddingLeft() + getPaddingRight(), widthSpec),
                resolveSize(usedHeight + getPaddingTop() + getPaddingBottom(), heightSpec));
        }
        @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            int available = right - left - getPaddingLeft() - getPaddingRight();
            int hGap = dp(props.getSpacing());
            int vGap = Math.round((float) (props.getVerticalSpacing() * getResources().getDisplayMetrics().density));
            int x = 0, y = getPaddingTop(), rowHeight = 0;
            List<View> row = new ArrayList<>();
            for (int i = 0; i <= getChildCount(); i++) {
                View child = i < getChildCount() ? getChildAt(i) : null;
                int needed = child == null ? Integer.MAX_VALUE
                    : (row.isEmpty() ? 0 : hGap) + child.getMeasuredWidth();
                if (!row.isEmpty() && (child == null || x + needed > available)) {
                    int rowWidth = x;
                    int rowX = getPaddingLeft() + (props.isCenterHorizontal() ? Math.max(0, (available - rowWidth) / 2) : 0);
                    for (View item : row) {
                        item.layout(rowX, y, rowX + item.getMeasuredWidth(), y + item.getMeasuredHeight());
                        rowX += item.getMeasuredWidth() + hGap;
                    }
                    y += rowHeight + vGap; row.clear(); x = 0; rowHeight = 0;
                }
                if (child != null) {
                    x += (row.isEmpty() ? 0 : hGap) + child.getMeasuredWidth();
                    rowHeight = Math.max(rowHeight, child.getMeasuredHeight());
                    row.add(child);
                }
            }
        }
    }
    private final class TileLayout extends ViewGroup {
        private final GridFlowProps props;
        TileLayout(Context context, GridFlowProps props) {
            super(context); this.props = props;
            if (props.getMinWidth() > 0) setMinimumWidth(dimension(props.getMinWidth()));
        }
        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            int tileWidth = dimension(props.getTileWidth() > 0 ? props.getTileWidth() : 120);
            int tileHeight = dimension(props.getTileHeight() > 0 ? props.getTileHeight() : 80);
            int gap = dp(props.getSpacingHorizontal());
            int width = View.MeasureSpec.getMode(widthSpec) == View.MeasureSpec.UNSPECIFIED
                ? Math.max(tileWidth, getMinimumWidth()) : View.MeasureSpec.getSize(widthSpec);
            int contentWidth = Math.max(tileWidth, width - getPaddingLeft() - getPaddingRight());
            int columns = Math.max(1, (contentWidth + gap) / (tileWidth + gap));
            int rows = (getChildCount() + columns - 1) / columns;
            int childWidthSpec = View.MeasureSpec.makeMeasureSpec(tileWidth, View.MeasureSpec.EXACTLY);
            int childHeightSpec = View.MeasureSpec.makeMeasureSpec(tileHeight, View.MeasureSpec.EXACTLY);
            for (int i = 0; i < getChildCount(); i++) getChildAt(i).measure(childWidthSpec, childHeightSpec);
            int desiredHeight = getPaddingTop() + getPaddingBottom() + rows * tileHeight
                + Math.max(0, rows - 1) * dp(props.getSpacingVertical());
            setMeasuredDimension(resolveSize(width, widthSpec), resolveSize(desiredHeight, heightSpec));
        }
        @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            if (getChildCount() == 0) return;
            int tileWidth = getChildAt(0).getMeasuredWidth(), tileHeight = getChildAt(0).getMeasuredHeight();
            int hGap = dp(props.getSpacingHorizontal()), vGap = dp(props.getSpacingVertical());
            int contentWidth = right - left - getPaddingLeft() - getPaddingRight();
            int columns = Math.max(1, (contentWidth + hGap) / (tileWidth + hGap));
            int usedWidth = Math.min(columns, getChildCount()) * tileWidth
                + Math.max(0, Math.min(columns, getChildCount()) - 1) * hGap;
            int startX = getPaddingLeft() + (props.isCenterHorizontal() ? Math.max(0, (contentWidth - usedWidth) / 2) : 0);
            for (int i = 0; i < getChildCount(); i++) {
                int column = i % columns, row = i / columns;
                int x = startX + column * (tileWidth + hGap);
                int y = getPaddingTop() + row * (tileHeight + vGap);
                getChildAt(i).layout(x, y, x + tileWidth, y + tileHeight);
            }
        }
    }
    private final class BoundedTableScroll extends ScrollView {
        private final SimpleTableProps props;
        BoundedTableScroll(Context context, SimpleTableProps props) { super(context); this.props = props; }
        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            if (props.getMaxWidth() != null) widthSpec = cap(widthSpec, dimension(props.getMaxWidth()));
            if (props.getMaxHeight() != null) heightSpec = cap(heightSpec, dimension(props.getMaxHeight()));
            super.onMeasure(widthSpec, heightSpec);
        }
        private int cap(int spec, int limit) {
            int size = View.MeasureSpec.getSize(spec);
            int mode = View.MeasureSpec.getMode(spec);
            if (mode == View.MeasureSpec.EXACTLY && size <= limit) return spec;
            return View.MeasureSpec.makeMeasureSpec(mode == View.MeasureSpec.UNSPECIFIED
                ? limit : Math.min(size, limit), View.MeasureSpec.AT_MOST);
        }
    }
    private final ViewGroup host;
    private final Map<String, View> views = new HashMap<>();
    private final Map<String, EditText> inputFields = new HashMap<>();
    private final Map<String, com.google.android.material.textfield.TextInputLayout> inputLayouts = new HashMap<>();
    private final Map<String, Component> components = new HashMap<>();
    private final Map<String, ListBlock> listBlocks = new HashMap<>();
    private final Map<String, List<Runnable>> componentCleanup = new HashMap<>();
    private final Map<String, LinearLayout> tableRows = new HashMap<>();
    private final Map<String, Object> tableSelection = new HashMap<>();
    private final Set<View> listAnchors = Collections.newSetFromMap(new IdentityHashMap<>());
    private Consumer<Event> events;
    private final Set<String> updating = new HashSet<>();
    public AndroidNativeBridge(ViewGroup host) { this.host = host; }
    private void checkThread() {
        if (Looper.myLooper() != Looper.getMainLooper())
            throw new IllegalStateException("The bridge must run on the Android UI thread");
    }
    private void styleText(TextView view, Text text, ThemeInterface theme) {
        styleTextView(view, text.props(), theme);
    }
    private void styleTextView(TextView view, megalodonte.props.TextProps props, ThemeInterface theme) {
        Integer size = props.getFontSizeState() == null
                ? props.getFontSize() : props.getFontSizeState().get();
        view.setTextSize(size == null ? theme.typography().body() : ScaleProvider.scale(size));
        String textColor = props.getTextColorState() == null
                ? props.getTextColor() : props.getTextColorState().get();
        String themedColor = switch (props.getTone()) {
            case PRIMARY -> theme.colors().textPrimary();
            case SECONDARY, DISABLED -> theme.colors().textSecondary();
            case INVERTED -> theme.colors().background();
        };
        view.setTextColor(color(textColor == null ? themedColor : textColor));
        String weight = props.getFontWeightState() == null
                ? props.getFontWeight() : props.getFontWeightState().get();
        String family = props.getFontFamily() == null ? theme.typography().fontFamily() : props.getFontFamily();
        Typeface typeface = family == null || family.isBlank() ? Typeface.DEFAULT : Typeface.create(family, Typeface.NORMAL);
        view.setTypeface(typeface, "bold".equalsIgnoreCase(weight) ? Typeface.BOLD : Typeface.NORMAL);
        if (props.isCentered()) {
            view.setGravity(Gravity.CENTER_HORIZONTAL);
            view.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        }
    }
    @Override public void mount(Component root, Consumer<Event> events) {
        checkThread();
        close();
        this.events = events;
        host.setBackgroundColor(color(ThemeManager.theme().colors().background()));
        host.addView(create(root), new ViewGroup.LayoutParams(-1, -1));
    }
    private View create(Component component) {
        List<Runnable> cleanup = new ArrayList<>();
        View view;
        if (component instanceof MenuBar menuBar) {
            view = AndroidMenuBar.create(host.getContext(), menuBar);
        } else if (component instanceof Text text) {
            TextView nativeText = new TextView(host.getContext());
            nativeText.setText(text.value());
            styleText(nativeText, text, ThemeManager.getTheme());
            Runnable restyle = () -> {
                if (Looper.myLooper() == Looper.getMainLooper()) styleText(nativeText, text, ThemeManager.getTheme());
                else nativeText.post(() -> styleText(nativeText, text, ThemeManager.getTheme()));
            };
            if (text.props().getFontSizeState() != null) {
                Subscription sizeSubscription = text.props().getFontSizeState().observe(size -> restyle.run());
                cleanup.add(sizeSubscription::close);
            }
            if (text.props().getTextColorState() != null) {
                Subscription colorSubscription = text.props().getTextColorState().observe(value -> restyle.run());
                cleanup.add(colorSubscription::close);
            }
            if (text.props().getFontWeightState() != null) {
                Subscription weightSubscription = text.props().getFontWeightState().observe(value -> restyle.run());
                cleanup.add(weightSubscription::close);
            }
            nativeText.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            view = nativeText;
        } else if (component instanceof Button button) {
            android.widget.Button nativeButton = new android.widget.Button(host.getContext());
            nativeButton.setText(button.label());
            if (button.accessibleLabel() != null) {
                nativeButton.setContentDescription(button.accessibleLabel());
            }
            styleButton(nativeButton, button.props(), ThemeManager.theme());
            styleButtonIcon(nativeButton, button);
            Runnable restyleButton = () -> {
                Runnable update = () -> {
                    styleButton(nativeButton, button.props(), ThemeManager.theme());
                    styleButtonIcon(nativeButton, button);
                };
                if (Looper.myLooper() == Looper.getMainLooper()) update.run();
                else nativeButton.post(update);
            };
            if (button.props().getBgColorState() != null) {
                Subscription backgroundSubscription = button.props().getBgColorState().observe(value -> restyleButton.run());
                cleanup.add(backgroundSubscription::close);
            }
            if (button.props().getFontSizeState() != null) {
                Subscription subscription = button.props().getFontSizeState().observe(value -> restyleButton.run());
                cleanup.add(subscription::close);
            }
            if (button.props().getTextColorState() != null) {
                Subscription subscription = button.props().getTextColorState().observe(value -> restyleButton.run());
                cleanup.add(subscription::close);
            }
            if (button.props().getFontWeightState() != null) {
                Subscription subscription = button.props().getFontWeightState().observe(value -> restyleButton.run());
                cleanup.add(subscription::close);
            }
            nativeButton.setLayoutParams(new ViewGroup.LayoutParams(button.props().isFillWidth() ? -1 : -2,
                    button.props().getHeight() < 0 ? -2 : dp(button.props().getHeight())));
            nativeButton.setOnClickListener(v -> {
                if (events != null) {
                    events.accept(new Event(button.bridgeId(), "click"));
                    styleButton(nativeButton, button.props(), ThemeManager.theme());
                }
            });
            view = nativeButton;
        } else if (component instanceof ResourceIcon icon) {
            ImageView image = new ImageView(host.getContext());
            Drawable drawable = resolveDrawable(icon.resource());
            if (icon.tint() != null) drawable.setTint(color(icon.tint()));
            image.setImageDrawable(drawable);
            image.setContentDescription(icon.description());
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setLayoutParams(new ViewGroup.LayoutParams(dp(icon.size()), dp(icon.size())));
            view = image;
        } else if (component instanceof Select select) {
            view = createSelect(select, cleanup);
        } else if (component instanceof DatePicker datePicker) {
            view = createDatePicker(datePicker, cleanup);
        } else if (component instanceof Card card) {
            FrameLayout surface = new FrameLayout(host.getContext());
            styleCard(surface, card.props(), ThemeManager.theme());
            surface.addView(create(card.content()), new FrameLayout.LayoutParams(-1,
                card.props().hasFillHeight() ? -1 : -2));
            surface.setLayoutParams(new ViewGroup.LayoutParams(
                card.props().hasFillWidth() ? -1
                    : card.props().hasFixedWidth() ? dp(card.props().getWidth()) : -2,
                card.props().hasFillHeight() ? -1
                    : card.props().hasFixedHeight() ? dp(card.props().getHeight()) : -2));
            view = surface;
        } else if (component instanceof Clickable clickable) {
            view = createClickable(clickable);
        } else if (component instanceof Swipeable swipeable) {
            view = createSwipeable(swipeable);
        } else if (component instanceof Rectangle rectangle) {
            View shape = new View(host.getContext());
            styleShape(shape, rectangle.props(), false, ThemeManager.theme());
            shape.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            shape.setLayoutParams(new ViewGroup.LayoutParams(dp(rectangle.width()), dp(rectangle.height())));
            view = shape;
        } else if (component instanceof Square square) {
            View shape = new View(host.getContext());
            styleShape(shape, square.props(), false, ThemeManager.theme());
            shape.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            shape.setLayoutParams(new ViewGroup.LayoutParams(dp(square.size()), dp(square.size())));
            view = shape;
        } else if (component instanceof Circle circle) {
            View shape = new View(host.getContext());
            styleShape(shape, circle.props(), true, ThemeManager.theme());
            shape.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            shape.setLayoutParams(new ViewGroup.LayoutParams(dp(circle.diameter()), dp(circle.diameter())));
            view = shape;
        } else if (component instanceof Stack stack) {
            FrameLayout frame = new FrameLayout(host.getContext());
            frame.setClipChildren(false);
            for (Stack.Placement placement : stack.placements()) {
                View childView = create(placement.component());
                ViewGroup.LayoutParams requested = childView.getLayoutParams();
                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    requested == null ? -2 : requested.width,
                    requested == null ? -2 : requested.height);
                // Como o StackPane do desktop: filhos comuns ficam centralizados.
                params.gravity = stack.isAlignTopLeft() ? Gravity.TOP | Gravity.START : Gravity.CENTER;
                if (placement.corner() != null) {
                    params.gravity = switch (placement.corner()) {
                        case TOP_LEFT -> Gravity.TOP | Gravity.START;
                        case TOP_RIGHT -> Gravity.TOP | Gravity.END;
                        case BOTTOM_LEFT -> Gravity.BOTTOM | Gravity.START;
                        case BOTTOM_RIGHT -> Gravity.BOTTOM | Gravity.END;
                    };
                    int margin = dp(placement.margin());
                    params.setMargins(margin, margin, margin, margin);
                }
                frame.addView(childView, params);
            }
            view = frame;
        } else if (component instanceof CircleIndicator indicator) {
            View dot = new View(host.getContext());
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(color(indicator.color()));
            dot.setBackground(circle);
            dot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            dot.setLayoutParams(new ViewGroup.LayoutParams(dp(indicator.diameter()), dp(indicator.diameter())));
            view = dot;
        } else if (component instanceof Canva canva) {
            FrameLayout surface = new BoundedFrameLayout(host.getContext(), canva.props());
            styleCanva(surface, canva.props(), ThemeManager.theme());
            if (canva.props().getOnClick() != null)
                surface.setOnClickListener(ignored -> canva.props().getOnClick().run());
            for (Canva.Placement placement : canva.placements()) {
                View childView = create(placement.component());
                ViewGroup.LayoutParams requested = childView.getLayoutParams();
                int childWidth = requested == null ? -2 : requested.width;
                int childHeight = requested == null ? -2 : requested.height;
                if (placement.component() instanceof LinearComponent childLayout) {
                    childWidth = dimension(childLayout.props().getWidth());
                    childHeight = dimension(childLayout.props().getHeight());
                }
                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    childWidth, childHeight);
                params.leftMargin = Math.round((float) (placement.x() * host.getResources().getDisplayMetrics().density));
                params.topMargin = Math.round((float) (placement.y() * host.getResources().getDisplayMetrics().density));
                surface.addView(childView, params);
            }
            surface.setLayoutParams(new ViewGroup.LayoutParams(
                dimension(canva.props().getWidth()), dimension(canva.props().getHeight())));
            view = surface;
        } else if (component instanceof FlowRow flow) {
            FlowLayout layout = new FlowLayout(host.getContext(), flow.props());
            styleFlowRow(layout, flow.props(), ThemeManager.theme());
            for (Component child : flow.children()) layout.addView(create(child));
            view = layout;
        } else if (component instanceof GridFlow grid) {
            TileLayout layout = new TileLayout(host.getContext(), grid.props());
            for (Component child : grid.children()) layout.addView(create(child));
            view = layout;
        } else if (component instanceof SimpleTable<?> table) {
            view = createSimpleTable(table, cleanup);
        } else if (component instanceof Image image) {
            ImageView imageView = new ImageView(host.getContext());
            imageView.setContentDescription(image.description);
            imageView.setAdjustViewBounds(image.props.isPreserveRatio());
            imageView.setScaleType(image.props.isPreserveRatio()
                    ? ImageView.ScaleType.FIT_CENTER : ImageView.ScaleType.FIT_XY);
            imageView.setLayoutParams(new ViewGroup.LayoutParams(dp(image.width), dp(image.height)));
            setImageSource(imageView, image.source.get());
            cleanup.add(image.source.observe(source -> setImageSource(imageView, source))::close);
            view = imageView;
        } else if (component instanceof megalodonte.components.SpacerVertical || component instanceof megalodonte.components.SpacerHorizontal) {
            view = new View(host.getContext());
        } else if (component instanceof Input input) {
            boolean decorated = input.props.getVariant() != InputProps.Variant.PLAIN;
            Context fieldContext = decorated
                ? new ContextThemeWrapper(host.getContext(), com.google.android.material.R.style.Theme_Material3_DayNight_NoActionBar)
                : host.getContext();
            EditText field = decorated
                ? new com.google.android.material.textfield.TextInputEditText(fieldContext)
                : new EditText(fieldContext);
            field.setInputType(InputType.TYPE_CLASS_TEXT | (input.password() ? InputType.TYPE_TEXT_VARIATION_PASSWORD : 0)
                | (input.multiline() ? InputType.TYPE_TEXT_FLAG_MULTI_LINE : 0));
            field.setSingleLine(!input.multiline());
            field.setText(input.value());
            field.setEnabled(!input.props.isDisabled());
            if (!input.props.isEditable()) field.setKeyListener(null);
            int imeAction = imeAction(input);
            field.setImeOptions(imeAction);
            TextWatcher watcher = new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
                @Override public void onTextChanged(CharSequence text, int start, int before, int count) { }
                @Override public void afterTextChanged(Editable value) {
                    if (events != null && !updating.contains(input.bridgeId())) events.accept(new Event(input.bridgeId(), "change", value.toString()));
                }
            };
            field.addTextChangedListener(watcher);
            field.setOnEditorActionListener((v, action, event) -> {
                boolean hardwareEnter = event != null && event.getKeyCode() == android.view.KeyEvent.KEYCODE_ENTER;
                if (action == EditorInfo.IME_ACTION_NONE && (!hardwareEnter || input.multiline())) return false;
                int resolvedAction = action == EditorInfo.IME_ACTION_NONE ? imeAction : action;
                if (events != null) events.accept(new Event(input.bridgeId(), "keyboardAction",
                    (Runnable) () -> performDefaultImeAction(field, resolvedAction)));
                return true;
            });
            cleanup.add(() -> { field.removeTextChangedListener(watcher); field.setOnEditorActionListener(null); });
            inputFields.put(input.bridgeId(), field);
            if (decorated) {
                com.google.android.material.textfield.TextInputLayout layout =
                    new com.google.android.material.textfield.TextInputLayout(fieldContext);
                layout.setBoxBackgroundMode(input.props.getVariant() == InputProps.Variant.OUTLINED
                    ? com.google.android.material.textfield.TextInputLayout.BOX_BACKGROUND_OUTLINE
                    : com.google.android.material.textfield.TextInputLayout.BOX_BACKGROUND_FILLED);
                layout.setHint(input.props.getLabel());
                layout.setPlaceholderText(input.props.getPlaceholder());
                layout.addView(field, new com.google.android.material.textfield.TextInputLayout.LayoutParams(-1, -2));
                inputLayouts.put(input.bridgeId(), layout);
                view = layout;
            } else {
                field.setHint(input.props.getPlaceholder());
                view = field;
            }
            view.setLayoutParams(new ViewGroup.LayoutParams(
                input.props.getWidth() < 0 ? input.props.getWidth() : dp(input.props.getWidth()),
                input.props.getHeight() == -1 ? -1
                    : input.props.getHeight() < 0
                        ? (input.multiline() && input.props.getMinHeight() < 0 && input.props.getMaxHeight() < 0
                            ? dp(120) : -2)
                        : dp(input.props.getHeight())));
            com.google.android.material.textfield.TextInputLayout inputLayout = inputLayouts.get(input.bridgeId());
            styleInput(field, inputLayout, input.props, ThemeManager.theme());
            styleInputIcon(field, input, ThemeManager.theme());
            Runnable restyleInput = () -> {
                Runnable update = () -> styleInput(field, inputLayout, input.props, ThemeManager.theme());
                if (Looper.myLooper() == Looper.getMainLooper()) update.run();
                else field.post(update);
            };
            if (input.props.getFontSizeState() != null) {
                Subscription subscription = input.props.getFontSizeState().observe(value -> restyleInput.run());
                cleanup.add(subscription::close);
            }
            if (input.props.getTextColorState() != null) {
                Subscription subscription = input.props.getTextColorState().observe(value -> restyleInput.run());
                cleanup.add(subscription::close);
            }
            if (input.props.getFontWeightState() != null) {
                Subscription subscription = input.props.getFontWeightState().observe(value -> restyleInput.run());
                cleanup.add(subscription::close);
            }
        } else if (component instanceof Checkbox checkbox) {
            CheckBox field = new CheckBox(host.getContext());
            field.setText(checkbox.label);
            field.setChecked(Boolean.TRUE.equals(checkbox.state.get()));
            styleTextView(field, checkbox.props, ThemeManager.theme());
            field.setButtonTintList(ColorStateList.valueOf(color(ThemeManager.theme().colors().primary())));
            Runnable restyleCheckbox = () -> {
                Runnable update = () -> styleTextView(field, checkbox.props, ThemeManager.theme());
                if (Looper.myLooper() == Looper.getMainLooper()) update.run();
                else field.post(update);
            };
            if (checkbox.props.getFontSizeState() != null) {
                Subscription subscription = checkbox.props.getFontSizeState().observe(value -> restyleCheckbox.run());
                cleanup.add(subscription::close);
            }
            if (checkbox.props.getTextColorState() != null) {
                Subscription subscription = checkbox.props.getTextColorState().observe(value -> restyleCheckbox.run());
                cleanup.add(subscription::close);
            }
            if (checkbox.props.getFontWeightState() != null) {
                Subscription subscription = checkbox.props.getFontWeightState().observe(value -> restyleCheckbox.run());
                cleanup.add(subscription::close);
            }
            field.setOnCheckedChangeListener((button, value) -> {
                if (events != null && !updating.contains(checkbox.bridgeId())) events.accept(new Event(checkbox.bridgeId(), "change", value));
            });
            cleanup.add(() -> field.setOnCheckedChangeListener(null));
            view = field;
        } else if (component instanceof Switch toggle) {
            Context toggleContext = new ContextThemeWrapper(host.getContext(),
                com.google.android.material.R.style.Theme_Material3_DayNight_NoActionBar);
            com.google.android.material.materialswitch.MaterialSwitch field =
                new com.google.android.material.materialswitch.MaterialSwitch(toggleContext);
            field.setText(toggle.accessibleLabel());
            field.setContentDescription(toggle.accessibleLabel());
            field.setChecked(Boolean.TRUE.equals(toggle.state().get()));
            field.setOnCheckedChangeListener((button, value) -> {
                if (events != null && !updating.contains(toggle.bridgeId()))
                    events.accept(new Event(toggle.bridgeId(), "change", value));
            });
            cleanup.add(() -> field.setOnCheckedChangeListener(null));
            styleSwitch(field, toggle, ThemeManager.theme());
            view = field;
        } else if (component instanceof ProgressBar progress) {
            android.widget.ProgressBar field = new android.widget.ProgressBar(host.getContext(), null, android.R.attr.progressBarStyleHorizontal);
            field.setMax(100);
            view = field;
        } else if (component instanceof Scroll scroll) {
            ScrollView field = new ScrollView(host.getContext());
            clipToOwnBounds(field);
            field.setFillViewport(true);
            field.addView(create(scroll.children().get(0)), new ScrollView.LayoutParams(-1, -2));
            bindScrollPosition(field, scroll.scrollYState());
            view = field;
        } else if (component instanceof Show show) {
            FrameLayout field = new FrameLayout(host.getContext());
            field.setClipChildren(false);
            for (Component child : show.children())
                field.addView(create(child), new FrameLayout.LayoutParams(-1, -2));
            view = field;
        } else if (component instanceof LinearComponent container) {
            LinearLayout layout = new BoundedLinearLayout(host.getContext(), container.props());
            // Como no JavaFX, o layout não corta o que o filho desenha fora dele
            // (sombras de Card, por exemplo).
            layout.setClipChildren(false);
            layout.setClipToPadding(false);
            if (container.props().getOnClick() != null)
                layout.setOnClickListener(v -> container.props().getOnClick().run());
            layout.setOrientation(component instanceof Row ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
            int verticalGravity = switch (container.props().getVerticalAlignment()) {
                case TOP -> Gravity.TOP;
                case CENTER -> Gravity.CENTER_VERTICAL;
                case BOTTOM -> Gravity.BOTTOM;
            };
            int horizontalGravity = switch (container.props().getHorizontalAlignment()) {
                case START -> Gravity.START;
                case CENTER -> Gravity.CENTER_HORIZONTAL;
                case END -> Gravity.END;
            };
            layout.setGravity(verticalGravity | horizontalGravity);
            styleLayoutBackground(layout, container, ThemeManager.theme());
            applyLayoutPadding(layout, container.props());
            for (Component child : container.children()) {
                if (child instanceof ForEach<?> forEach) {
                    mountListBlock(layout, container, forEach);
                } else {
                    View childView = create(child);
                    layout.addView(childView, linearParams(container, child, childView));
                }
            }
            applySpacing(layout, container.props().getSpacing(), component instanceof Row);
            view = layout;
        } else if (component instanceof ForEach<?>) {
            throw new IllegalArgumentException("ForEach must be a direct child of a Column or Row");
        } else throw new IllegalArgumentException("Unsupported component: " + component.getClass());
        view.setTag(component.bridgeId());
        components.put(component.bridgeId(), component);
        if (views.putIfAbsent(component.bridgeId(), view) != null)
            throw new IllegalArgumentException("Duplicate component id: " + component.bridgeId());
        if (!cleanup.isEmpty()) componentCleanup.put(component.bridgeId(), cleanup);
        return view;
    }
    private View createClickable(Clickable clickable) {
        FrameLayout surface = new FrameLayout(host.getContext());
        View child = create(clickable.content());
        ViewGroup.LayoutParams requested = child.getLayoutParams();
        int width = requested == null ? -2 : requested.width;
        int height = requested == null ? -2 : requested.height;
        // Layouts recebem a largura do pai (linearParams); aqui o pai é o
        // Clickable, então ele lê o fillWidth/fillHeight do próprio layout.
        if (clickable.content() instanceof LinearComponent layout) {
            width = dimension(layout.props().getWidth());
            height = dimension(layout.props().getHeight());
        }
        surface.addView(child, new FrameLayout.LayoutParams(width, height));
        surface.setLayoutParams(new ViewGroup.LayoutParams(width == -1 ? -1 : -2, height == -1 ? -1 : -2));
        // A sombra do filho (ex.: Card com elevação) passa da borda; sem isso
        // ela sai cortada em retângulo. O ripple usa o formato do filho como
        // máscara para respeitar cantos arredondados e não vazar.
        surface.setClipChildren(false);
        // Ripple translúcido (~12%) sobre o conteúdo: uma cor sólida o apagaria.
        int ripple = (color(ThemeManager.theme().colors().textPrimary()) & 0x00FFFFFF) | 0x1F000000;
        Drawable childShape = child.getBackground();
        Drawable mask = childShape != null && childShape.getConstantState() != null
            ? childShape.getConstantState().newDrawable().mutate()
            : new android.graphics.drawable.ColorDrawable(Color.WHITE);
        surface.setForeground(new RippleDrawable(ColorStateList.valueOf(ripple), null, mask));
        surface.setClickable(true);
        surface.setFocusable(true);
        surface.setEnabled(clickable.isEnabled());
        surface.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host,
                    android.view.accessibility.AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(android.widget.Button.class.getName());
            }
        });
        surface.setOnClickListener(ignored -> clickable.performClick());
        return surface;
    }
    private View createSwipeable(Swipeable swipeable) {
        View child = create(swipeable.content());
        ViewGroup.LayoutParams requested = child.getLayoutParams();
        int width = requested == null ? -2 : requested.width;
        int height = requested == null ? -2 : requested.height;
        if (swipeable.content() instanceof LinearComponent layout) {
            width = dimension(layout.props().getWidth());
            height = dimension(layout.props().getHeight());
        }
        int touchSlop = ViewConfiguration.get(host.getContext()).getScaledTouchSlop();
        int threshold = dp(swipeable.thresholdDp());
        FrameLayout surface = new FrameLayout(host.getContext()) {
            private float downX, downY;
            private boolean dragging;

            // Intercepta só arrastes horizontais: toques e rolagem vertical
            // continuam chegando ao conteúdo e ao Scroll pai.
            @Override public boolean onInterceptTouchEvent(MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN -> { downX = event.getX(); downY = event.getY(); dragging = false; }
                    case MotionEvent.ACTION_MOVE -> {
                        float dx = event.getX() - downX, dy = event.getY() - downY;
                        if (Math.abs(dx) > touchSlop && Math.abs(dx) > Math.abs(dy)) {
                            dragging = true;
                            getParent().requestDisallowInterceptTouchEvent(true);
                        }
                    }
                    default -> { }
                }
                return dragging;
            }

            @Override public boolean onTouchEvent(MotionEvent event) {
                float dx = event.getX() - downX;
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN -> { downX = event.getX(); downY = event.getY(); dragging = false; return true; }
                    case MotionEvent.ACTION_MOVE -> {
                        if (!dragging && Math.abs(dx) > touchSlop) {
                            dragging = true;
                            getParent().requestDisallowInterceptTouchEvent(true);
                        }
                        if (dragging) child.setTranslationX(dx);
                        return true;
                    }
                    case MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        child.animate().translationX(0).setDuration(180).start();
                        boolean swiped = dragging && event.getActionMasked() == MotionEvent.ACTION_UP
                            && Math.abs(dx) >= threshold;
                        dragging = false;
                        if (swiped) swipeable.performSwipe(dx < 0);
                        return true;
                    }
                    default -> { return super.onTouchEvent(event); }
                }
            }
        };
        surface.addView(child, new FrameLayout.LayoutParams(width, height));
        surface.setLayoutParams(new ViewGroup.LayoutParams(width == -1 ? -1 : -2, height == -1 ? -1 : -2));
        surface.setClipChildren(true);
        return surface;
    }
    private void mountListBlock(LinearLayout layout, LinearComponent container, ForEach<?> forEach) {
        View anchor = new View(host.getContext());
        anchor.setVisibility(View.GONE);
        listAnchors.add(anchor);
        layout.addView(anchor, new LinearLayout.LayoutParams(0, 0));
        ListBlock block = new ListBlock(container, layout, container.props().getSpacing(), anchor);
        for (Component child : forEach.components()) {
            View childView = create(child);
            layout.addView(childView, linearParams(container, child, childView));
            block.components.add(child);
            block.views.add(childView);
        }
        if (listBlocks.putIfAbsent(forEach.bridgeId(), block) != null)
            throw new IllegalArgumentException("Duplicate reactive list id: " + forEach.bridgeId());
    }
    @Override public void setChildren(String componentId, List<Component> children) {
        checkThread();
        ListBlock block = listBlocks.get(componentId);
        if (block == null) throw new IllegalArgumentException("Not a mounted reactive list: " + componentId);
        List<Component> next = List.copyOf(children);
        for (Component previous : block.components) discard(previous);
        for (View previous : block.views) block.parent.removeView(previous);
        block.components.clear();
        block.views.clear();
        int index = block.parent.indexOfChild(block.anchor) + 1;
        for (Component child : next) {
            View childView = create(child);
            block.parent.addView(childView, index++, linearParams(block.container, child, childView));
            block.components.add(child);
            block.views.add(childView);
        }
        applySpacing(block.parent, block.spacing, block.horizontal);
    }
    private LinearLayout.LayoutParams linearParams(LinearComponent container, Component child, View childView) {
        boolean horizontal = container instanceof Row;
        int width = -2, height = -2;
        if (child instanceof LinearComponent childLayout) {
            width = dimension(childLayout.props().getWidth()); height = dimension(childLayout.props().getHeight());
        } else if (child instanceof Scroll && !horizontal) {
            width = -1;
        } else if (child instanceof Show && !horizontal) {
            width = -1;
        }
        ViewGroup.LayoutParams requested = childView.getLayoutParams();
        if (requested != null) {
            if (width == -2 && requested.width != -2) width = requested.width;
            if (height == -2 && requested.height != -2) height = requested.height;
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, height);
        if (height == -1 && !horizontal) { params.height = 0; params.weight = 1; }
        if (width == -1 && horizontal) { params.width = 0; params.weight = 1; }
        if (child instanceof megalodonte.components.SpacerVertical space) {
            if (space.percent != null && !horizontal) {
                params.width = 0; params.height = 0; params.weight = space.percent;
            } else {
                params.width = 0; params.height = space.flexible && !horizontal ? 0 : dp(space.size.get());
                if (space.flexible && !horizontal) params.weight = 1;
            }
        } else if (child instanceof megalodonte.components.SpacerHorizontal space) {
            if (space.percent != null && horizontal) {
                params.height = 0; params.width = 0; params.weight = space.percent;
            } else {
                params.height = 0; params.width = space.flexible && horizontal ? 0 : dp(space.size.get());
                if (space.flexible && horizontal) params.weight = 1;
            }
        }
        return params;
    }
    private void applySpacing(LinearLayout layout, int spacing, boolean horizontal) {
        int visible = 0;
        for (int i = 0; i < layout.getChildCount(); i++) {
            View child = layout.getChildAt(i);
            if (listAnchors.contains(child)) continue;
            if (!(child.getLayoutParams() instanceof LinearLayout.LayoutParams params)) continue;
            if (visible == 0) {
                params.topMargin = 0;
                params.setMarginStart(0);
            } else if (horizontal) {
                params.setMarginStart(dp(spacing));
            } else {
                params.topMargin = dp(spacing);
            }
            child.setLayoutParams(params);
            visible++;
        }
    }
    private void discard(Component component) {
        if (component instanceof ForEach<?> forEach) {
            ListBlock block = listBlocks.remove(forEach.bridgeId());
            if (block != null) listAnchors.remove(block.anchor);
            for (Component child : forEach.components()) discard(child);
        } else {
            for (Component child : component.children()) discard(child);
        }
        components.remove(component.bridgeId());
        views.remove(component.bridgeId());
        inputFields.remove(component.bridgeId());
        inputLayouts.remove(component.bridgeId());
        tableRows.remove(component.bridgeId());
        tableSelection.remove(component.bridgeId());
        List<Runnable> cleanup = componentCleanup.remove(component.bridgeId());
        if (cleanup != null) cleanup.forEach(Runnable::run);
    }
    private int dp(int value) { return Math.round(value * host.getResources().getDisplayMetrics().density); }
    private int dimension(double value) { return value < 0 ? (int) value : dp((int) Math.round(value)); }
    /** Parses a color with the shared CSS rules; see {@link AndroidColors}. */
    private int color(String value) { return AndroidColors.parse(value); }
    @Override public BackendContract contract() {
        return new BackendContract("android", BackendContract.CURRENT_VERSION,
            Set.of(Capability.TEXT, Capability.BUTTON, Capability.CONTAINER, Capability.REACTIVE_STATE, Capability.THEME_TOKENS,
                Capability.INPUT, Capability.CHECKBOX, Capability.SWITCH, Capability.PROGRESS, Capability.ROW, Capability.COLUMN,
                Capability.SCROLL, Capability.CONDITIONAL_RENDERING, Capability.SPACING, Capability.LIST_RENDERING,
                Capability.IMAGE));
    }
    @Override public void applyTheme(ThemeInterface theme) {
        checkThread();
        host.setBackgroundColor(color(theme.colors().background()));
        views.forEach((id, view) -> {
            Component component = components.get(id);
            if (component instanceof Input input) {
                EditText field = inputFields.get(id);
                com.google.android.material.textfield.TextInputLayout layout = inputLayouts.get(id);
                if (field != null) {
                    styleInput(field, layout, input.props, theme);
                    styleInputIcon(field, input, theme);
                }
                if (layout != null) {
                    layout.setPlaceholderTextColor(ColorStateList.valueOf(color(theme.colors().placeholder())));
                }
                return;
            }
            if (component instanceof Switch && view instanceof com.google.android.material.materialswitch.MaterialSwitch toggle) {
                styleSwitch(toggle, (Switch) component, theme);
                return;
            }
            if (component instanceof Select select) {
                styleSelect(view, select.props, theme);
                if (view instanceof Spinner spinner && spinner.getSelectedView() instanceof TextView label)
                    styleTextView(label, select.props, theme);
                return;
            }
            if (component instanceof DatePicker datePicker && view instanceof EditText field) {
                styleDatePicker(field, datePicker.props, theme);
                return;
            }
            if (component instanceof Square square) styleShape(view, square.props(), false, theme);
            if (component instanceof Rectangle rectangle) styleShape(view, rectangle.props(), false, theme);
            if (component instanceof Circle circle) styleShape(view, circle.props(), true, theme);
            if (component instanceof Card card) {
                styleCard(view, card.props(), theme);
                return;
            }
            if (component instanceof Canva canva) {
                styleCanva(view, canva.props(), theme);
                return;
            }
            if (component instanceof FlowRow flow) {
                styleFlowRow(view, flow.props(), theme);
                return;
            }
            if (component instanceof SimpleTable<?> table) {
                LinearLayout rows = tableRows.get(id);
                if (rows != null) populateSimpleTable(table, rows, theme);
                styleSimpleTable(view, table.props(), theme);
                return;
            }
            if (view instanceof TextView nativeText) {
                if (component instanceof Button button) {
                    styleButton((android.widget.Button) view, button.props(), theme);
                } else if (component instanceof Text text) {
                    styleText(nativeText, text, theme);
                } else if (component instanceof Checkbox checkbox) {
                    styleTextView(nativeText, checkbox.props, theme);
                    ((CheckBox) view).setButtonTintList(ColorStateList.valueOf(color(theme.colors().primary())));
                }
                if (!(component instanceof Text) && !(component instanceof Checkbox)
                        && !(component instanceof Button)) {
                    if (theme.typography().fontFamily() != null)
                        nativeText.setTypeface(Typeface.create(theme.typography().fontFamily(), Typeface.NORMAL));
                    else nativeText.setTypeface(Typeface.DEFAULT);
                }
            } else if (component instanceof MenuBar menuBar && view instanceof Toolbar toolbar)
                AndroidMenuBar.applyStyle(toolbar, menuBar, theme);
            else if (component instanceof LinearComponent layout)
                styleLayoutBackground(view, layout, theme);
            else if (view instanceof android.widget.ProgressBar progress)
                progress.setProgressTintList(ColorStateList.valueOf(color(theme.colors().primary())));
        });
    }
    @Override public void setValue(String id, Object value) {
        checkThread();
        View view = views.get(id);
        Component component = components.get(id);
        if (view == null) throw new IllegalArgumentException("Unknown mounted component: " + id);
        updating.add(id);
        try {
            if (component instanceof Input && value instanceof String text) {
                EditText field = inputFields.get(id);
                if (field == null) throw new IllegalStateException("Mounted Input has no native field: " + id);
                if (!field.getText().toString().equals(text)) { field.setText(text); field.setSelection(text.length()); }
            } else if (component instanceof Checkbox && (value == null || value instanceof Boolean))
                ((CheckBox) view).setChecked(Boolean.TRUE.equals(value));
            else if (component instanceof Switch && (value == null || value instanceof Boolean))
                ((com.google.android.material.materialswitch.MaterialSwitch) view).setChecked(Boolean.TRUE.equals(value));
            else if (component instanceof ProgressBar && (value == null || value instanceof Integer))
                ((android.widget.ProgressBar) view).setProgress(value == null ? 0 : Math.max(0, Math.min(100, (Integer) value)));
            else if (component instanceof Show show && (value == null || value instanceof Boolean)) {
                boolean visible = Boolean.TRUE.equals(value);
                ViewGroup group = (ViewGroup) view;
                group.getChildAt(0).setVisibility(visible ? View.VISIBLE : View.GONE);
                if (group.getChildCount() > 1) group.getChildAt(1).setVisibility(visible ? View.GONE : View.VISIBLE);
                view.setVisibility(visible || group.getChildCount() > 1 ? View.VISIBLE : View.GONE);
            } else if (value instanceof Integer size && (component instanceof megalodonte.components.SpacerVertical || component instanceof megalodonte.components.SpacerHorizontal)) {
                ViewGroup.LayoutParams params = view.getLayoutParams();
                if (component instanceof megalodonte.components.SpacerVertical space && !space.flexible) params.height = dp(Math.max(0, size));
                if (component instanceof megalodonte.components.SpacerHorizontal space && !space.flexible) params.width = dp(Math.max(0, size));
                view.setLayoutParams(params);
            } else throw new IllegalArgumentException("Invalid property update for " + component.getClass().getSimpleName());
        } finally { updating.remove(id); }
    }
    @Override public void setText(String id, String value) {
        checkThread();
        View view = views.get(id);
        if (!(components.get(id) instanceof Text) || !(view instanceof TextView))
            throw new IllegalArgumentException("Not a mounted Text: " + id);
        ((TextView) view).setText(value);
    }
    @Override public void close() {
        checkThread();
        events = null;
        componentCleanup.values().forEach(runs -> runs.forEach(Runnable::run));
        componentCleanup.clear();
        listBlocks.clear();
        listAnchors.clear();
        updating.clear();
        views.values().forEach(view -> {
            if (!(view instanceof android.widget.AdapterView)) view.setOnClickListener(null);
        });
        views.clear();
        inputFields.clear();
        inputLayouts.clear();
        tableRows.clear();
        tableSelection.clear();
        components.clear();
        host.removeAllViews();
    }

    //------------------
    private void styleSwitch(com.google.android.material.materialswitch.MaterialSwitch toggle,
                             Switch component, ThemeInterface theme) {
        int[][] states = { { android.R.attr.state_checked }, { -android.R.attr.state_checked } };
        toggle.setTrackTintList(new ColorStateList(states, new int[] {
            color(theme.colors().primary()), color(theme.colors().secondary())
        }));
        int thumb = color(theme.colors().surface());
        toggle.setThumbTintList(new ColorStateList(states, new int[] { thumb, thumb }));
        toggle.setTextColor(color(component.props().resolveTextColor(theme)));
        toggle.setTextSize(component.props().getFontSize() == null
            ? theme.typography().body() : ScaleProvider.scale(component.props().getFontSize()));
        toggle.setTypeface(theme.typography().fontFamily() == null
            ? Typeface.DEFAULT : Typeface.create(theme.typography().fontFamily(), Typeface.NORMAL));
    }

    private View createSelect(Select select, List<Runnable> cleanup) {
        SelectProps props = select.props;
        Context context = host.getContext();
        View control;
        if (props.isSearchable()) {
            AutoCompleteTextView field = new AutoCompleteTextView(context);
            ArrayAdapter<String> adapter = new ArrayAdapter<>(context,
                android.R.layout.simple_dropdown_item_1line, select.options);
            field.setAdapter(adapter);
            field.setThreshold(0);
            field.setOnClickListener(ignored -> field.showDropDown());
            field.setOnItemClickListener((parent, row, position, id) -> {
                String chosen = adapter.getItem(position);
                if (chosen != null) select.state.set(chosen);
            });
            Subscription subscription = select.state.observe(value -> {
                String selected = value == null ? "" : value;
                if (!field.getText().toString().equals(selected)) field.setText(selected, false);
            });
            cleanup.add(subscription::close);
            cleanup.add(() -> { field.setOnClickListener(null); field.setOnItemClickListener(null); });
            control = field;
        } else {
            Spinner spinner = new BoundedSpinner(context, props);
            ArrayAdapter<String> adapter = new ArrayAdapter<>(context,
                android.R.layout.simple_spinner_item, select.options) {
                @Override public View getView(int position, View reused, ViewGroup parent) {
                    View row = super.getView(position, reused, parent);
                    if (row instanceof TextView label) styleTextView(label, props, ThemeManager.theme());
                    return row;
                }
                @Override public View getDropDownView(int position, View reused, ViewGroup parent) {
                    View row = super.getDropDownView(position, reused, parent);
                    if (row instanceof TextView label) styleTextView(label, props, ThemeManager.theme());
                    return row;
                }
            };
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinner.setAdapter(adapter);
            spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override public void onNothingSelected(AdapterView<?> parent) { }
                @Override public void onItemSelected(AdapterView<?> parent, View row, int position, long id) {
                    if (position < select.options.size()) {
                        String chosen = select.options.get(position);
                        if (!chosen.equals(select.state.get())) select.state.set(chosen);
                    }
                }
            });
            Subscription subscription = select.state.observe(value -> {
                int index = select.options.indexOf(value);
                if (index >= 0 && spinner.getSelectedItemPosition() != index) spinner.setSelection(index);
            });
            cleanup.add(subscription::close);
            cleanup.add(() -> spinner.setOnItemSelectedListener(null));
            control = spinner;
        }
        styleSelect(control, props, ThemeManager.theme());
        Runnable restyle = () -> {
            Runnable update = () -> {
                styleSelect(control, props, ThemeManager.theme());
                if (control instanceof Spinner spinner) {
                    ((ArrayAdapter<?>) spinner.getAdapter()).notifyDataSetChanged();
                }
            };
            if (Looper.myLooper() == Looper.getMainLooper()) update.run();
            else control.post(update);
        };
        if (props.getFontSizeState() != null) {
            Subscription subscription = props.getFontSizeState().observe(value -> restyle.run());
            cleanup.add(subscription::close);
        }
        if (props.getTextColorState() != null) {
            Subscription subscription = props.getTextColorState().observe(value -> restyle.run());
            cleanup.add(subscription::close);
        }
        if (props.getFontWeightState() != null) {
            Subscription subscription = props.getFontWeightState().observe(value -> restyle.run());
            cleanup.add(subscription::close);
        }
        return control;
    }

    private void styleSelect(View view, SelectProps props, ThemeInterface theme) {
        view.setEnabled(!props.isDisabled());
        if (props.isFillWidth()) {
            ViewGroup.LayoutParams params = view.getLayoutParams();
            if (params == null) params = new ViewGroup.LayoutParams(-1, -2);
            else params.width = -1;
            view.setLayoutParams(params);
        }
        if (props.getHeight() > 0) {
            ViewGroup.LayoutParams params = view.getLayoutParams();
            if (params == null) params = new ViewGroup.LayoutParams(-2, dp(props.getHeight()));
            else params.height = dp(props.getHeight());
            view.setLayoutParams(params);
        }
        if (props.getMinWidth() > 0) view.setMinimumWidth(dimension(props.getMinWidth()));
        if (view instanceof AutoCompleteTextView field) {
            if (props.getMaxWidth() > 0) field.setMaxWidth(dimension(props.getMaxWidth()));
            styleTextView(field, props, theme);
        }
        int[] padding = props.getPadding();
        if (padding[0] >= 0 || padding[1] >= 0 || padding[2] >= 0 || padding[3] >= 0)
            view.setPadding(padding[3] < 0 ? view.getPaddingLeft() : dp(padding[3]),
                padding[0] < 0 ? view.getPaddingTop() : dp(padding[0]),
                padding[1] < 0 ? view.getPaddingRight() : dp(padding[1]),
                padding[2] < 0 ? view.getPaddingBottom() : dp(padding[2]));
        boolean hasCustomBackground = props.getBgColor() != null || props.getBorderColor() != null
                || props.getBorderWidth() > 0 || props.getBorderRadius() > 0 || props.isBorderDashed();
        GradientDrawable background = null;
        if (hasCustomBackground) {
            background = new GradientDrawable();
            background.setColor(color(props.getBgColor() == null
                ? theme.colors().surface() : props.getBgColor()));
            background.setCornerRadius(dp(props.getBorderRadius() > 0
                ? props.getBorderRadius() : theme.border().radiusMd()));
            int strokeWidth = props.getBorderWidth() > 0 ? props.getBorderWidth() : theme.border().width();
            stroke(background, strokeWidth, color(props.getBorderColor() == null
                ? theme.colors().border() : props.getBorderColor()), props);
        }
        if (view instanceof Spinner) {
            // Use the same thin chevron for default and styled selects.
            String explicitColor = props.getTextColorState() == null ? props.getTextColor() : props.getTextColorState().get();
            String themedColor = switch (props.getTone()) {
                case PRIMARY -> theme.colors().textPrimary();
                case SECONDARY, DISABLED -> theme.colors().textSecondary();
                case INVERTED -> theme.colors().background();
            };
            int arrowColor = color(explicitColor == null ? themedColor : explicitColor);
            android.graphics.drawable.Drawable arrow = new android.graphics.drawable.Drawable() {
                private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

                {
                    paint.setStyle(android.graphics.Paint.Style.STROKE);
                    paint.setStrokeWidth(dp(1));
                    paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                    paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);
                    paint.setColor(arrowColor);
                }

                @Override
                public void draw(android.graphics.Canvas canvas) {
                    android.graphics.Rect bounds = getBounds();
                    float centerX = bounds.exactCenterX();
                    float centerY = bounds.exactCenterY();
                    float halfWidth = dp(5);
                    float halfHeight = dp(3);
                    android.graphics.Path path = new android.graphics.Path();
                    path.moveTo(centerX - halfWidth, centerY - halfHeight);
                    path.lineTo(centerX, centerY + halfHeight);
                    path.lineTo(centerX + halfWidth, centerY - halfHeight);
                    canvas.drawPath(path, paint);
                }

                @Override
                public void setAlpha(int alpha) { paint.setAlpha(alpha); }

                @Override
                public void setColorFilter(android.graphics.ColorFilter colorFilter) { paint.setColorFilter(colorFilter); }

                @Override
                public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }

                @Override
                public int getIntrinsicWidth() { return dp(20); }

                @Override
                public int getIntrinsicHeight() { return dp(20); }
            };
            android.graphics.drawable.Drawable base = background != null ? background : new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT);
            android.graphics.drawable.LayerDrawable layers = new android.graphics.drawable.LayerDrawable(
                    new android.graphics.drawable.Drawable[] { base, arrow });
            layers.setLayerGravity(1, android.view.Gravity.END | android.view.Gravity.CENTER_VERTICAL);
            layers.setLayerInsetEnd(1, dp(12));
            int minRightPadding = dp(36);
            if (view.getPaddingRight() < minRightPadding) {
                view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), minRightPadding, view.getPaddingBottom());
            }
            view.setBackground(layers);
            return;
        }
        if (background != null) view.setBackground(background);
    }

    private View createDatePicker(DatePicker component, List<Runnable> cleanup) {
        DatePickerProps props = component.props;
        EditText field = new EditText(host.getContext());
        field.setFocusable(props.isEditable());
        field.setFocusableInTouchMode(props.isEditable());
        field.setSingleLine(true);
        field.setHint(props.getPlaceholder());
        DateTimeFormatter formatter = props.getFormatter() == null
            ? DateTimeFormatter.ISO_LOCAL_DATE : props.getFormatter();
        Runnable updateText = () -> {
            String iso = component.state.get();
            String shown = iso == null ? "" : iso;
            if (!shown.isBlank()) {
                try { shown = LocalDate.parse(shown).format(formatter); }
                catch (RuntimeException ignored) { }
            }
            if (!field.getText().toString().equals(shown)) field.setText(shown);
        };
        if (props.getValueState() != null && props.getValueState().get() != null)
            component.state.set(props.getValueState().get().toString());
        Subscription valueSubscription = component.state.observe(iso -> {
            updateText.run();
            if (props.getValueState() != null && iso != null && !iso.isBlank()) {
                try {
                    LocalDate date = LocalDate.parse(iso);
                    if (!date.equals(props.getValueState().get())) props.getValueState().set(date);
                } catch (RuntimeException ignored) { }
            }
        });
        cleanup.add(valueSubscription::close);
        if (props.getValueState() != null) {
            Subscription dateSubscription = props.getValueState().observe(date -> {
                String iso = date == null ? "" : date.toString();
                if (!iso.equals(component.state.get())) component.state.set(iso);
            });
            cleanup.add(dateSubscription::close);
        }
        Runnable openPicker = () -> {
            LocalDate initial;
            try { initial = LocalDate.parse(component.state.get()); }
            catch (RuntimeException error) { initial = LocalDate.now(); }
            new DatePickerDialog(host.getContext(), (picker, year, month, day) ->
                component.state.set(LocalDate.of(year, month + 1, day).toString()),
                initial.getYear(), initial.getMonthValue() - 1, initial.getDayOfMonth()).show();
        };
        if (props.isEditable()) {
            field.setOnLongClickListener(ignored -> { openPicker.run(); return true; });
            field.setOnFocusChangeListener((ignored, focused) -> {
                if (focused) return;
                try {
                    String iso = LocalDate.parse(field.getText().toString(), formatter).toString();
                    if (!iso.equals(component.state.get())) component.state.set(iso);
                } catch (RuntimeException error) { updateText.run(); }
            });
        } else field.setOnClickListener(ignored -> openPicker.run());
        cleanup.add(() -> {
            field.setOnClickListener(null);
            field.setOnLongClickListener(null);
            field.setOnFocusChangeListener(null);
        });
        styleDatePicker(field, props, ThemeManager.theme());
        return field;
    }

    private void styleDatePicker(EditText field, DatePickerProps props, ThemeInterface theme) {
        field.setHint(props.getPlaceholder());
        field.setTextSize(props.getFontSize() > 0
            ? ScaleProvider.scale(props.getFontSize()) : theme.typography().body());
        String themedColor = switch (props.getTone()) {
            case PRIMARY -> theme.colors().textPrimary();
            case SECONDARY, DISABLED -> theme.colors().textSecondary();
            case INVERTED -> theme.colors().background();
        };
        field.setTextColor(color(props.getColor() == null ? themedColor : props.getColor()));
        field.setHintTextColor(color(theme.colors().placeholder()));
        if (props.getWidth() > 0 || props.getHeight() > 0) {
            ViewGroup.LayoutParams params = field.getLayoutParams();
            if (params == null) params = new ViewGroup.LayoutParams(-2, -2);
            if (props.getWidth() > 0) params.width = dp(props.getWidth());
            if (props.getHeight() > 0) params.height = dp(props.getHeight());
            field.setLayoutParams(params);
        }
        int[] padding = props.getPadding();
        if (padding[0] >= 0 || padding[1] >= 0 || padding[2] >= 0 || padding[3] >= 0)
            field.setPadding(padding[3] < 0 ? field.getPaddingLeft() : dp(padding[3]),
                padding[0] < 0 ? field.getPaddingTop() : dp(padding[0]),
                padding[1] < 0 ? field.getPaddingRight() : dp(padding[1]),
                padding[2] < 0 ? field.getPaddingBottom() : dp(padding[2]));
        if (props.getBgColor() != null || props.getBorderColor() != null
                || props.getBorderWidth() > 0 || props.getBorderRadius() > 0 || props.isBorderDashed()) {
            GradientDrawable background = new GradientDrawable();
            background.setColor(color(props.getBgColor() == null
                ? theme.colors().surface() : props.getBgColor()));
            background.setCornerRadius(dp(props.getBorderRadius() > 0
                ? props.getBorderRadius() : theme.border().radiusMd()));
            int strokeWidth = props.getBorderWidth() > 0 ? props.getBorderWidth() : theme.border().width();
            stroke(background, strokeWidth, color(props.getBorderColor() == null
                ? theme.colors().border() : props.getBorderColor()), props);
            field.setBackground(background);
        }
    }

    private void applyLayoutPadding(View view, megalodonte.props.LayoutProps<?> props) {
        int[] sides = props.getPaddingSides(); // top, right, down, left
        view.setPadding(dp(sides[3]), dp(sides[0]), dp(sides[1]), dp(sides[2]));
    }

    /** Keeps a Scroll's vertical position (dp) in its State and restores it after layout. */
    private void bindScrollPosition(ScrollView field, megalodonte.base.state.State<Integer> position) {
        if (position == null) return;
        float density = host.getResources().getDisplayMetrics().density;
        field.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override public void onLayoutChange(View view, int left, int top, int right, int bottom,
                                                 int oldLeft, int oldTop, int oldRight, int oldBottom) {
                field.removeOnLayoutChangeListener(this);
                Integer saved = position.get();
                if (saved != null && saved > 0) field.scrollTo(0, dp(saved));
            }
        });
        field.setOnScrollChangeListener((view, x, y, oldX, oldY) -> {
            int value = Math.round(y / density);
            Integer current = position.get();
            if (current == null || current != value) position.set(value);
        });
    }

    /**
     * Quem corta o conteúdo rolado de um ScrollView é o pai; como os layouts
     * não cortam os filhos (para não cortar sombras), a rolagem passaria por
     * cima dos vizinhos. O recorte pelo contorno vale independentemente do pai.
     */
    private static void clipToOwnBounds(View scroll) {
        scroll.setOutlineProvider(android.view.ViewOutlineProvider.BOUNDS);
        scroll.setClipToOutline(true);
    }

    /** Paints a solid or dashed border; widths and dash lengths are in dp. */
    private void stroke(GradientDrawable drawable, int width, int color, megalodonte.props.DashedBorder<?> props) {
        if (props.isBorderDashed())
            drawable.setStroke(dp(width), color, dp(props.getBorderDash()), dp(props.getBorderGap()));
        else drawable.setStroke(dp(width), color);
    }

    private void styleShape(View view, ShapeProps props, boolean oval, ThemeInterface theme) {
        GradientDrawable shape = new GradientDrawable();
        if (oval) shape.setShape(GradientDrawable.OVAL);
        else shape.setCornerRadius(dp(props.getBorderRadius()));
        if (props.hasBgGradient()) paintGradient(shape, props.getBgGradient());
        else shape.setColor(color(props.getBgColor() == null ? theme.colors().hover() : props.getBgColor()));
        if (props.getBorderWidth() > 0 || props.getBorderColor() != null || props.isBorderDashed()) {
            int width = props.getBorderWidth() > 0 ? props.getBorderWidth() : Math.max(1, theme.border().width());
            stroke(shape, width, color(props.getBorderColor() == null
                ? theme.colors().border() : props.getBorderColor()), props);
        }
        view.setBackground(shape);
    }
    /** Paints a shared LinearGradient into a native GradientDrawable. */
    private void paintGradient(GradientDrawable drawable, megalodonte.common_platform.LinearGradient gradient) {
        List<String> stops = gradient.colors();
        int[] colors = new int[stops.size()];
        for (int i = 0; i < colors.length; i++) colors[i] = color(stops.get(i));
        drawable.setOrientation(gradientOrientation(gradient.angle()));
        drawable.setColors(colors);
    }
    private static GradientDrawable.Orientation gradientOrientation(int angle) {
        return switch (angle) {
            case 45 -> GradientDrawable.Orientation.BL_TR;
            case 90 -> GradientDrawable.Orientation.BOTTOM_TOP;
            case 135 -> GradientDrawable.Orientation.BR_TL;
            case 180 -> GradientDrawable.Orientation.RIGHT_LEFT;
            case 225 -> GradientDrawable.Orientation.TR_BL;
            case 270 -> GradientDrawable.Orientation.TOP_BOTTOM;
            case 315 -> GradientDrawable.Orientation.TL_BR;
            default -> GradientDrawable.Orientation.LEFT_RIGHT;
        };
    }

    private void styleCard(View surface, CardProps props, ThemeInterface theme) {
        GradientDrawable background = new GradientDrawable();
        if (props.hasBgGradient()) {
            paintGradient(background, props.getBgGradient());
        } else {
            background.setColor(color(props.getBgColor() == null
                ? theme.colors().surface() : props.getBgColor()));
        }
        if (props.hasCornerRadii()) {
            int[] corners = props.getCornerRadii();
            float[] radii = new float[8];
            for (int i = 0; i < 4; i++) radii[i * 2] = radii[i * 2 + 1] = dp(corners[i]);
            background.setCornerRadii(radii);
        } else {
            background.setCornerRadius(dp(props.getBorderRadius() > 0
                ? props.getBorderRadius() : theme.border().radiusMd()));
        }
        // borderColor ou borderDashed sozinhos também ligam a borda, com a espessura do tema.
        if (props.getBorderWidth() > 0 || props.getBorderColor() != null || props.isBorderDashed()) {
            int width = props.getBorderWidth() > 0 ? props.getBorderWidth() : Math.max(1, theme.border().width());
            stroke(background, width, color(props.getBorderColor() == null
                ? theme.colors().border() : props.getBorderColor()), props);
        }
        surface.setBackground(background);
        surface.setElevation(dp(props.getElevation()));
        int[] padding = props.getPadding();
        int fallback = theme.padding().xs();
        surface.setPadding(padding[3] < 0 ? fallback : dp(padding[3]),
            padding[0] < 0 ? fallback : dp(padding[0]),
            padding[1] < 0 ? fallback : dp(padding[1]),
            padding[2] < 0 ? fallback : dp(padding[2]));
    }

    private void styleCanva(View surface, CanvaProps props, ThemeInterface theme) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color(props.getBgColor() == null
            ? theme.colors().background() : props.getBgColor()));
        background.setCornerRadius(dp(props.getBorderRadius() > 0
            ? props.getBorderRadius() : theme.border().radiusMd()));
        if (props.getBorderWidth() > 0 || props.isBorderDashed())
            stroke(background, props.getBorderWidth() > 0 ? props.getBorderWidth() : Math.max(1, theme.border().width()),
                color(props.getBorderColor() == null ? theme.colors().border() : props.getBorderColor()), props);
        surface.setBackground(background);
        applyLayoutPadding(surface, props);
    }

    private void styleFlowRow(View surface, FlowRowProps props, ThemeInterface theme) {
        surface.setBackgroundColor(color(props.getBgColor() == null
            ? theme.colors().background() : props.getBgColor()));
        applyLayoutPadding(surface, props);
        if (props.getOnClick() != null) surface.setOnClickListener(ignored -> props.getOnClick().run());
        ViewGroup.LayoutParams params = surface.getLayoutParams();
        if (params == null) params = new ViewGroup.LayoutParams(
            props.hasFillWidth() ? -1 : dimension(props.getWidth()), dimension(props.getHeight()));
        surface.setLayoutParams(params);
    }

    private View createSimpleTable(SimpleTable<?> table, List<Runnable> cleanup) {
        BoundedTableScroll vertical = new BoundedTableScroll(host.getContext(), table.props());
        vertical.setFillViewport(true);
        clipToOwnBounds(vertical);
        HorizontalScrollView horizontal = new HorizontalScrollView(host.getContext());
        LinearLayout rows = new LinearLayout(host.getContext());
        rows.setOrientation(LinearLayout.VERTICAL);
        horizontal.addView(rows, new HorizontalScrollView.LayoutParams(-2, -2));
        vertical.addView(horizontal, new ScrollView.LayoutParams(-1, -2));
        tableRows.put(table.bridgeId(), rows);
        populateSimpleTable(table, rows, ThemeManager.theme());
        if (table.data() != null) {
            Subscription subscription = table.data().observe(items -> {
                Runnable update = () -> populateSimpleTable(table, rows, ThemeManager.theme());
                if (Looper.myLooper() == Looper.getMainLooper()) update.run(); else rows.post(update);
            });
            cleanup.add(subscription::close);
        }
        styleSimpleTable(vertical, table.props(), ThemeManager.theme());
        return vertical;
    }

    private void populateSimpleTable(SimpleTable<?> table, LinearLayout rows, ThemeInterface theme) {
        rows.removeAllViews();
        rows.setShowDividers(LinearLayout.SHOW_DIVIDER_MIDDLE);
        GradientDrawable divider = new GradientDrawable();
        divider.setColor(color(table.props().getSeparatorColor() == null
            ? theme.colors().border() : table.props().getSeparatorColor()));
        divider.setSize(1, dp(1));
        rows.setDividerDrawable(divider);
        rows.addView(simpleTableRow(table, null, -1, true, theme));
        List<?> items = table.visibleItems();
        for (int i = 0; i < items.size(); i++) rows.addView(simpleTableRow(table, items.get(i), i, false, theme));
    }

    private View simpleTableRow(SimpleTable<?> table, Object item, int index, boolean header, ThemeInterface theme) {
        LinearLayout row = new LinearLayout(host.getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        String background = header
            ? valueOr(table.props().getHeaderBgColor(), theme.colors().surface())
            : tableSelection.get(table.bridgeId()) == item
                ? valueOr(table.props().getSelectionColor(), theme.colors().selection())
                : index % 2 == 0 || !table.props().isStriped()
                    ? valueOr(table.props().getRowEvenColor(), theme.colors().surface())
                    : valueOr(table.props().getRowOddColor(), theme.colors().background());
        row.setBackgroundColor(color(background));
        List<? extends SimpleTable.Column<?>> columns = table.columns();
        for (SimpleTable.Column<?> column : columns) {
            TextView cell = new TextView(host.getContext());
            String text;
            if (header) text = column.title();
            else {
                Object value = tableValue(column, item);
                text = value == null ? "" : value.toString();
            }
            cell.setText(text);
            cell.setTextColor(color(header
                ? valueOr(table.props().getHeaderTextColor(), theme.colors().textSecondary())
                : valueOr(table.props().getRowTextColor(), theme.colors().textPrimary())));
            cell.setTypeface(header ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            cell.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            cell.setPadding(dp(12), dp(8), dp(12), dp(8));
            int width = column.width() == null ? dp(140) : dimension(column.width());
            int height = header && table.props().getHeaderHeight() > 0
                ? dp(table.props().getHeaderHeight()) : -2;
            row.addView(cell, new LinearLayout.LayoutParams(width, height));
        }
        if (!header) {
            int ripple = color(valueOr(table.props().getRowHoverColor(), theme.colors().hover()));
            row.setForeground(new RippleDrawable(ColorStateList.valueOf(ripple), null, null));
            long[] lastClick = {0L};
            row.setOnClickListener(ignored -> {
                long now = android.os.SystemClock.uptimeMillis();
                if (now - lastClick[0] < 350) dispatchTableDoubleClick(table, item);
                lastClick[0] = now;
                tableSelection.put(table.bridgeId(), item);
                dispatchTableSelect(table, item);
                LinearLayout mountedRows = tableRows.get(table.bridgeId());
                if (mountedRows != null) populateSimpleTable(table, mountedRows, ThemeManager.theme());
            });
            row.setFocusable(true);
            row.setOnFocusChangeListener((ignored, focused) -> {
                if (focused) row.setBackgroundColor(color(valueOr(table.props().getFocusColor(), theme.colors().focusRing())));
                else {
                    LinearLayout mountedRows = tableRows.get(table.bridgeId());
                    if (mountedRows != null) populateSimpleTable(table, mountedRows, ThemeManager.theme());
                }
            });
        }
        return row;
    }

    private Object tableValue(SimpleTable.Column<?> column, Object item) {
        try { return ((java.util.function.Function<Object, Object>) column.valueExtractor()).apply(item); }
        catch (RuntimeException error) { return ""; }
    }

    @SuppressWarnings("unchecked")
    private void dispatchTableSelect(SimpleTable<?> table, Object item) {
        ((SimpleTable<Object>) table).dispatchSelect(item);
    }

    @SuppressWarnings("unchecked")
    private void dispatchTableDoubleClick(SimpleTable<?> table, Object item) {
        ((SimpleTable<Object>) table).dispatchDoubleClick(item);
    }

    private void styleSimpleTable(View table, SimpleTableProps props, ThemeInterface theme) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color(valueOr(props.getBgColor(), theme.colors().background())));
        background.setCornerRadius(dp(props.getBorderRadius() > 0
            ? props.getBorderRadius() : theme.border().radiusMd()));
        if (props.getBorderWidth() > 0 || props.isBorderDashed())
            stroke(background, props.getBorderWidth() > 0 ? props.getBorderWidth() : Math.max(1, theme.border().width()),
                color(valueOr(props.getBorderColor(), theme.colors().border())), props);
        table.setBackground(background);
    }

    private String valueOr(String value, String fallback) { return value == null ? fallback : value; }

    private void styleInput(EditText field,
                            com.google.android.material.textfield.TextInputLayout layout,
                            InputProps props, ThemeInterface theme) {
        Integer size = props.getFontSizeState() == null ? props.getFontSize() : props.getFontSizeState().get();
        field.setTextSize(size == null ? theme.typography().body() : ScaleProvider.scale(size));
        String explicitColor = props.getTextColorState() == null
            ? props.getTextColor() : props.getTextColorState().get();
        String themedColor = switch (props.getTone()) {
            case PRIMARY -> theme.colors().textPrimary();
            case SECONDARY, DISABLED -> theme.colors().textSecondary();
            case INVERTED -> theme.colors().background();
        };
        field.setTextColor(color(explicitColor == null ? themedColor : explicitColor));
        field.setHintTextColor(color(theme.colors().placeholder()));
        String family = props.getFontFamily() == null ? theme.typography().fontFamily() : props.getFontFamily();
        String weight = props.getFontWeightState() == null
            ? props.getFontWeight() : props.getFontWeightState().get();
        Typeface typeface = family == null || family.isBlank() ? Typeface.DEFAULT : Typeface.create(family, Typeface.NORMAL);
        field.setTypeface(typeface, "bold".equalsIgnoreCase(weight) ? Typeface.BOLD : Typeface.NORMAL);
        if (props.getMaxWidth() > 0) field.setMaxWidth(dp(props.getMaxWidth()));
        if (props.getMinHeight() > 0) field.setMinHeight(dp(props.getMinHeight()));
        if (props.getMaxHeight() > 0) field.setMaxHeight(dp(props.getMaxHeight()));
        int[] padding = props.getPadding();
        if (padding[0] >= 0 || padding[1] >= 0 || padding[2] >= 0 || padding[3] >= 0)
            field.setPadding(padding[3] < 0 ? field.getPaddingLeft() : dp(padding[3]),
                padding[0] < 0 ? field.getPaddingTop() : dp(padding[0]),
                padding[1] < 0 ? field.getPaddingRight() : dp(padding[1]),
                padding[2] < 0 ? field.getPaddingBottom() : dp(padding[2]));
        if (layout != null) {
            if (props.getMaxWidth() > 0) layout.setMaxWidth(dp(props.getMaxWidth()));
            layout.setDefaultHintTextColor(ColorStateList.valueOf(color(themedColor)));
            layout.setBoxStrokeColor(color(props.getBorderColor() == null
                ? theme.colors().primary() : props.getBorderColor()));
            if (props.getBgColor() != null) layout.setBoxBackgroundColor(color(props.getBgColor()));
            if (props.getBorderWidth() > 0) {
                layout.setBoxStrokeWidth(dp(props.getBorderWidth()));
                layout.setBoxStrokeWidthFocused(dp(props.getBorderWidth()));
            }
            if (props.getBorderRadius() > 0) {
                float radius = dp(props.getBorderRadius());
                layout.setBoxCornerRadii(radius, radius, radius, radius);
            }
        } else if (props.getBgColor() != null || props.getBorderColor() != null
                || props.getBorderWidth() > 0 || props.getBorderRadius() > 0 || props.isBorderDashed()) {
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(color(props.getBgColor() == null ? theme.colors().surface() : props.getBgColor()));
            shape.setCornerRadius(dp(props.getBorderRadius() > 0
                ? props.getBorderRadius() : theme.border().radiusMd()));
            int borderWidth = props.getBorderWidth() > 0 ? props.getBorderWidth() : theme.border().width();
            stroke(shape, borderWidth, color(props.getBorderColor() == null
                ? theme.colors().border() : props.getBorderColor()), props);
            field.setBackground(shape);
        }
    }

    private void styleLayoutBackground(View view, LinearComponent layout, ThemeInterface theme) {
        if (layout.props() instanceof ContainerProps container) {
            if (container.getBgImage() != null) {
                if (view.getBackground() instanceof CoverBitmapDrawable) return;
                try (InputStream stream = container.getClass().getResourceAsStream(container.getBgImage())) {
                    if (stream != null) {
                        Bitmap bitmap = BitmapFactory.decodeStream(stream);
                        if (bitmap != null) {
                            view.setBackground(new CoverBitmapDrawable(bitmap));
                            return;
                        }
                    }
                } catch (java.io.IOException error) {
                    throw new IllegalStateException("Could not load container background", error);
                }
            }
            if (container.hasBgGradient()) {
                GradientDrawable gradient = new GradientDrawable();
                paintGradient(gradient, container.getBgGradient());
                view.setBackground(gradient);
                return;
            }
            if (container.isThemeBackground()) {
                view.setBackgroundColor(color(theme.colors().background()));
                return;
            }
            if (container.isThemeSurface()) {
                view.setBackgroundColor(color(theme.colors().surface()));
                return;
            }
        }
        // Sem cor explícita o layout é transparente, como no desktop: o fundo
        // do tema fica no host (mount/applyTheme), senão uma Row dentro de um
        // Card ou Container colorido aparecia branca.
        if (layout.props().getBgColor() == null) view.setBackground(null);
        else view.setBackgroundColor(color(layout.props().getBgColor()));
    }

    private int imeAction(Input input) {
        return switch (input.props.getImeAction()) {
            case DONE -> EditorInfo.IME_ACTION_DONE;
            case NEXT -> EditorInfo.IME_ACTION_NEXT;
            case PREVIOUS -> EditorInfo.IME_ACTION_PREVIOUS;
            case GO -> EditorInfo.IME_ACTION_GO;
            case SEARCH -> EditorInfo.IME_ACTION_SEARCH;
            case SEND -> EditorInfo.IME_ACTION_SEND;
            case DEFAULT -> input.multiline() ? EditorInfo.IME_FLAG_NO_ENTER_ACTION : EditorInfo.IME_ACTION_DONE;
        };
    }

    private void performDefaultImeAction(EditText field, int action) {
        if (action == EditorInfo.IME_ACTION_NEXT || action == EditorInfo.IME_ACTION_PREVIOUS) {
            int direction = action == EditorInfo.IME_ACTION_NEXT ? View.FOCUS_FORWARD : View.FOCUS_BACKWARD;
            View target = field.focusSearch(direction);
            if (target != null) target.requestFocus();
        } else if (action == EditorInfo.IME_ACTION_DONE) {
            InputMethodManager keyboard = (InputMethodManager) host.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (keyboard != null) keyboard.hideSoftInputFromWindow(field.getWindowToken(), 0);
        }
    }

    private void styleButton(android.widget.Button b, ButtonProps p, ThemeInterface theme) {
        GradientDrawable shape = new GradientDrawable();
        megalodonte.common_platform.LinearGradient gradient = p.resolveBackgroundGradient();
        if (gradient != null) paintGradient(shape, gradient);
        else shape.setColor(color(p.resolveBackgroundColor(theme)));
        shape.setCornerRadius(dp(p.resolveBorderRadius(theme)));
        int borderWidth = p.isBorderDashed() ? Math.max(1, p.resolveBorderWidth(theme)) : p.resolveBorderWidth(theme);
        if (borderWidth > 0) stroke(shape, borderWidth, color(p.resolveBorderColor(theme)), p);

        int text = color(p.resolveTextColor(theme));
        int ripple = (text & 0x00FFFFFF) | 0x33000000; // feedback de toque, no lugar da animação de opacity do JavaFX
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(ripple), shape, null));
        b.setTextColor(text);
        b.setTextSize(ScaleProvider.scale(p.resolveFontSize()));
        String family = p.getFontFamily() == null ? theme.typography().fontFamily() : p.getFontFamily();
        String weight = p.getFontWeightState() == null ? p.getFontWeight() : p.getFontWeightState().get();
        Typeface typeface = family == null || family.isBlank() ? Typeface.DEFAULT : Typeface.create(family, Typeface.NORMAL);
        b.setTypeface(typeface, "bold".equalsIgnoreCase(weight) ? Typeface.BOLD : Typeface.NORMAL);
        if (p.isIconOnRight()) {
            Drawable[] drawables = b.getCompoundDrawablesRelative();
            if (drawables[0] != null && drawables[2] == null)
                b.setCompoundDrawablesRelative(drawables[2], drawables[1], drawables[0], drawables[3]);
        }

        // O Button nativo vem com caixa alta, sombra e minHeight/minWidth próprios;
        // sem isso o padding não manda no tamanho, como acontece no JavaFX.
        b.setAllCaps(false);
        b.setStateListAnimator(null);
        b.setMinHeight(0); b.setMinimumHeight(0);
        b.setMinWidth(0);  b.setMinimumWidth(0);

        int[] pad = p.resolvePaddingUnits(); // top, right, bottom, left
        b.setPadding(dp(pad[3]), dp(pad[0]), dp(pad[1]), dp(pad[2])); // Android: left, top, right, bottom
        buttonSidePadding.put(b, Math.min(dp(pad[3]), dp(pad[1])));

        b.setEnabled(p.getVariant() != ButtonVariant.DISABLED);
    }

    /** Places the Input icon before the text, 12dp away, tinted by the theme unless it has its own tint. */
    private void styleInputIcon(EditText field, Input input, ThemeInterface theme) {
        ResourceIcon icon = input.icon();
        if (icon == null) return;
        Drawable drawable = resolveDrawable(icon.resource());
        drawable.setBounds(0, 0, dp(icon.size()), dp(icon.size()));
        drawable.setTint(color(icon.tint() == null ? theme.colors().textSecondary() : icon.tint()));
        field.setCompoundDrawablesRelative(drawable, null, null, null);
        field.setCompoundDrawablePadding(dp(12));
    }

    private void styleButtonIcon(android.widget.Button view, Button button) {
        ResourceIcon icon = button.icon();
        if (icon == null) {
            view.setCompoundDrawablesRelative(null, null, null, null);
            return;
        }
        Drawable drawable = resolveDrawable(icon.resource());
        drawable.setBounds(0, 0, dp(icon.size()), dp(icon.size()));
        drawable.setTint(icon.tint() == null ? view.getCurrentTextColor() : color(icon.tint()));
        if (button.props().isIconOnRight()) view.setCompoundDrawablesRelative(null, null, drawable, null);
        else view.setCompoundDrawablesRelative(drawable, null, null, null);
        view.setCompoundDrawablePadding(dp(8));
        if (iconCenteredButtons.add(view)) view.addOnLayoutChangeListener(this::centerButtonIcon);
        centerButtonIcon(view, 0, 0, 0, 0, 0, 0, 0, 0);
    }

    private final Map<View, Integer> buttonSidePadding = new WeakHashMap<>();
    private final Set<View> iconCenteredButtons = Collections.newSetFromMap(new WeakHashMap<>());

    /**
     * O Button nativo põe o drawable na borda; num botão largo (fillWidth) o
     * ícone ficaria longe do texto. Ajusta o padding lateral para manter texto
     * e ícone juntos e centralizados, como no JavaFX.
     */
    private void centerButtonIcon(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
        if (!(v instanceof android.widget.Button button) || button.getWidth() == 0) return;
        Drawable[] drawables = button.getCompoundDrawablesRelative();
        Drawable icon = drawables[0] != null ? drawables[0] : drawables[2];
        if (icon == null) return;
        int text = Math.round(button.getPaint().measureText(String.valueOf(button.getText())));
        int content = text + icon.getBounds().width() + button.getCompoundDrawablePadding();
        int side = Math.max(buttonSidePadding.getOrDefault(button, 0), (button.getWidth() - content) / 2);
        if (button.getPaddingStart() == side && button.getPaddingEnd() == side) return;
        button.post(() -> button.setPaddingRelative(side, button.getPaddingTop(), side, button.getPaddingBottom()));
    }

    /**
     * Loads an image source into an {@link ImageView}.
     *
     * <p>Resolution order: explicit file/URI path, app asset, then Android drawable resource.
     * The drawable fallback accepts either {@code drawable/name}, a raw resource name, or a file
     * name whose stem matches a drawable resource.</p>
     *
     * @param image target Android view
     * @param source image source path or resource name
     */
    private static void setImageSource(ImageView image, String source) {
        if (source == null || source.isBlank()) { image.setImageDrawable(null); return; }
        try {
            Bitmap bitmap = null;
            if (source.startsWith("file:")) {
                bitmap = BitmapFactory.decodeFile(Uri.parse(source).getPath());
            } else if (source.startsWith("/")) {
                bitmap = BitmapFactory.decodeFile(source);
            } else {
                try (InputStream input = image.getContext().getAssets().open(source.replaceFirst("^/", ""))) {
                    bitmap = BitmapFactory.decodeStream(input);
                } catch (java.io.IOException missingAsset) {
                    // Fall back to a drawable resource below.
                }
            }
            if (bitmap != null) {
                image.setImageBitmap(bitmap);
                return;
            }
        } catch (RuntimeException ignored) {
            // Fall back to a drawable resource below.
        }

        String name = source.replaceFirst("^android:drawable/", "")
                .replaceFirst("^drawable/", "")
                .replaceFirst("^/", "")
                .replaceFirst("\\.[a-zA-Z0-9]+$", "");
        int id = image.getContext().getResources().getIdentifier(name, "drawable", image.getContext().getPackageName());
        if (id != 0) {
            image.setImageResource(id);
            return;
        }
        throw new IllegalArgumentException("Image not found: " + source);
    }

    private Drawable resolveDrawable(String resource) {
        String value = resource == null ? "" : resource.trim();
        String packageName = host.getContext().getPackageName();
        String name = value;
        if (value.startsWith("android:drawable/")) {
            packageName = "android";
            name = value.substring("android:drawable/".length());
        } else if (value.startsWith("drawable/")) {
            name = value.substring("drawable/".length());
        }
        int id = host.getContext().getResources().getIdentifier(name, "drawable", packageName);
        if (id == 0) throw new IllegalArgumentException("Android drawable not found: " + resource);
        Drawable drawable = "android".equals(packageName)
                ? android.content.res.Resources.getSystem().getDrawable(id, host.getContext().getTheme())
                : host.getContext().getDrawable(id);
        if (drawable == null) throw new IllegalArgumentException("Android drawable not found: " + resource);
        return drawable.mutate();
    }
}
