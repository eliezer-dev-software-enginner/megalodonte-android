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
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import android.text.TextUtils;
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
import megalodonte.components.PullToRefresh;
import megalodonte.components.Scroll;
import megalodonte.components.Select;
import megalodonte.components.DatePicker;
import megalodonte.components.Card;
import megalodonte.components.Clickable;
import megalodonte.components.Circle;
import megalodonte.components.Rectangle;
import megalodonte.components.Square;
import megalodonte.base.Haptics;
import megalodonte.components.Modal;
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
import megalodonte.Show;
import megalodonte.ForEach;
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
        /**
         * @param container Column or Row that declares the {@code ForEach}; a Row makes the block
         *                  horizontal, which decides whether spacing becomes a start or a top margin
         * @param parent    native layout that receives the item views directly (no wrapper view)
         * @param spacing   container spacing in dp, reapplied after every replacement of the items
         * @param anchor    invisible, zero-size view that marks where the block starts inside {@code parent}
         */
        ListBlock(LinearComponent container, LinearLayout parent, int spacing, View anchor) {
            this.container = container;
            this.parent = parent;
            this.horizontal = container instanceof Row;
            this.spacing = spacing;
            this.anchor = anchor;
        }
    }
    /**
     * {@link LinearLayout} that honors the shared {@code minWidth}, {@code maxWidth} and
     * {@code maxHeight} layout props, which the native LinearLayout has no attribute for.
     * Negative prop values mean "not set".
     */
    private final class BoundedLinearLayout extends LinearLayout {
        private final megalodonte.props.LayoutProps<?> props;
        /**
         * @param context context used to create the layout
         * @param props   layout props; {@code minWidth} (dp) is applied once here, the maximums
         *                are read again on every measure pass
         */
        BoundedLinearLayout(Context context, megalodonte.props.LayoutProps<?> props) {
            super(context);
            this.props = props;
            if (props.getMinWidth() >= 0) setMinimumWidth(dimension(props.getMinWidth()));
        }
        /**
         * Caps both specs at the configured maximums before LinearLayout measures its children,
         * so the children are laid out inside the bounded size.
         *
         * @param widthSpec  width measure spec offered by the parent
         * @param heightSpec height measure spec offered by the parent
         */
        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            super.onMeasure(cap(widthSpec, props.getMaxWidth()), cap(heightSpec, props.getMaxHeight()));
        }
        /**
         * Limits a measure spec to {@code maximum} dp. An {@code EXACTLY} spec already inside the
         * limit is kept; otherwise the result is {@code AT_MOST} the smaller of the parent size and
         * the limit, or {@code AT_MOST} the limit when the parent imposed no size
         * ({@code UNSPECIFIED}, e.g. inside a ScrollView). Example at density 2: a 300dp limit is
         * 600px, so a parent offering {@code EXACTLY 900px} becomes {@code AT_MOST 600px}.
         *
         * @param spec    measure spec received from the parent
         * @param maximum maximum size in dp; a negative value means unlimited
         * @return the spec to pass on to {@code super.onMeasure}; {@code spec} itself when unlimited
         */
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
    /**
     * Draws a bitmap scaled to cover its bounds and center-cropped, like CSS
     * {@code background-size: cover}. Used for container {@code bgImage} backgrounds, because the
     * platform BitmapDrawable can only stretch or tile the image.
     */
    private static final class CoverBitmapDrawable extends Drawable {
        private final Bitmap bitmap;
        private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        /** @param bitmap decoded image to draw; the drawable never recycles it */
        CoverBitmapDrawable(Bitmap bitmap) { this.bitmap = bitmap; }
        /**
         * Draws the centered part of the bitmap that, once scaled, exactly fills the bounds.
         * Nothing is drawn while the bounds are empty or after the bitmap was recycled.
         *
         * @param canvas canvas supplied by the view being drawn
         */
        @Override public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty() || bitmap.isRecycled()) return;
            // The larger ratio makes the image cover both axes; the excess on the other axis is cropped
            // equally on both sides. Example: a 1000x500 bitmap in 300x300 bounds gives
            // scale = max(0.3, 0.6) = 0.6, a 500x500 source region starting at left = 250, top = 0.
            float scale = Math.max((float) bounds.width() / bitmap.getWidth(),
                (float) bounds.height() / bitmap.getHeight());
            int sourceWidth = Math.min(bitmap.getWidth(), Math.round(bounds.width() / scale));
            int sourceHeight = Math.min(bitmap.getHeight(), Math.round(bounds.height() / scale));
            int left = (bitmap.getWidth() - sourceWidth) / 2;
            int top = (bitmap.getHeight() - sourceHeight) / 2;
            canvas.drawBitmap(bitmap, new Rect(left, top, left + sourceWidth, top + sourceHeight), bounds, paint);
        }
        /**
         * Applies a global opacity to the bitmap and redraws.
         *
         * @param alpha opacity from 0 (transparent) to 255 (opaque)
         */
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
        /**
         * Applies a color filter (for example a tint) to the bitmap and redraws.
         *
         * @param filter filter to use, or {@code null} to remove it
         */
        @Override public void setColorFilter(android.graphics.ColorFilter filter) {
            paint.setColorFilter(filter); invalidateSelf();
        }
        /**
         * Reports the drawable as translucent, since the bitmap may contain transparent pixels;
         * Android only uses this value as a compositing hint.
         *
         * @return {@link PixelFormat#TRANSLUCENT}
         */
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
    /**
     * Spinner that stops growing past {@code SelectProps.maxWidth}. A native Spinner sizes itself
     * to its widest option and, under an unbounded spec, can become wider than the screen.
     */
    private final class BoundedSpinner extends Spinner {
        private final SelectProps props;
        /**
         * @param context context used to create the spinner
         * @param props   select props read on every measure pass
         */
        BoundedSpinner(Context context, SelectProps props) { super(context); this.props = props; }
        /**
         * When {@code maxWidth} (dp) is positive and the parent spec is unbounded or wider, replaces
         * the width spec by {@code AT_MOST maxWidth}. A narrower parent spec and the height spec are
         * kept as received.
         *
         * @param widthSpec  width measure spec offered by the parent
         * @param heightSpec height measure spec offered by the parent
         */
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
    /**
     * FrameLayout used for {@code Canva}: applies {@code minWidth}, {@code maxWidth} and
     * {@code maxHeight} from {@link CanvaProps} with the same rules as {@code BoundedLinearLayout}.
     */
    private final class BoundedFrameLayout extends FrameLayout {
        private final CanvaProps props;
        /**
         * @param context context used to create the layout
         * @param props   canvas props; {@code minWidth} (dp) is applied once here, the maximums on
         *                every measure pass
         */
        BoundedFrameLayout(Context context, CanvaProps props) {
            super(context);
            this.props = props;
            if (props.getMinWidth() >= 0) setMinimumWidth(dimension(props.getMinWidth()));
        }
        /**
         * Caps both specs at the canvas maximums before FrameLayout measures the placed children.
         *
         * @param widthSpec  width measure spec offered by the parent
         * @param heightSpec height measure spec offered by the parent
         */
        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            super.onMeasure(cap(widthSpec, props.getMaxWidth()), cap(heightSpec, props.getMaxHeight()));
        }
        /**
         * Limits a measure spec to {@code maximum} dp; same rule as {@code BoundedLinearLayout.cap}:
         * an {@code EXACTLY} spec inside the limit is kept, anything else becomes {@code AT_MOST}
         * the smaller of the offered size and the limit.
         *
         * @param spec    measure spec received from the parent
         * @param maximum maximum size in dp; a negative value means unlimited
         * @return the spec to pass on to {@code super.onMeasure}
         */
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
    /**
     * Wrapping row for {@code FlowRow}, like the JavaFX FlowPane: children are placed left to
     * right with their own measured size, and a new line starts when the next child would pass
     * the available width. The horizontal gap is {@code spacing} (dp); the vertical gap is
     * {@code verticalSpacing}, a fractional dp value, which is why it is multiplied by the density
     * directly instead of going through {@code dp(int)}.
     */
    private final class FlowLayout extends ViewGroup {
        private final FlowRowProps props;
        /**
         * @param context context used to create the layout
         * @param props   flow props read on every measure and layout pass (gaps, centering)
         */
        FlowLayout(Context context, FlowRowProps props) { super(context); this.props = props; }
        /**
         * Measures every child with the parent's specs and simulates the line breaks: the measured
         * width is the widest line and the height is the sum of the line heights plus the vertical
         * gaps, both plus padding. With an {@code UNSPECIFIED} width there is no limit, so all
         * children stay on one line.
         *
         * @param widthSpec  width measure spec offered by the parent
         * @param heightSpec height measure spec offered by the parent
         */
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
        /**
         * Positions the children line by line with the sizes from {@link #onMeasure}. The loop runs
         * one extra iteration with a {@code null} child to flush the last line. With
         * {@code centerHorizontal} each line is centered inside the available width; otherwise lines
         * start at the left padding.
         *
         * @param changed whether this view's size or position changed
         * @param left    left edge relative to the parent, in px
         * @param top     top edge relative to the parent, in px
         * @param right   right edge relative to the parent, in px
         * @param bottom  bottom edge relative to the parent, in px
         */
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
    /**
     * Grid for {@code GridFlow}: every child gets the same tile size ({@code tileWidth} x
     * {@code tileHeight} dp, 120 x 80 when not set) and the tiles fill as many columns as fit
     * the width, wrapping into new rows.
     */
    private final class TileLayout extends ViewGroup {
        private final GridFlowProps props;
        /**
         * @param context context used to create the layout
         * @param props   grid props; a positive {@code minWidth} (dp) also sets the minimum width,
         *                which is the width used when the parent imposes none
         */
        TileLayout(Context context, GridFlowProps props) {
            super(context); this.props = props;
            if (props.getMinWidth() > 0) setMinimumWidth(dimension(props.getMinWidth()));
        }
        /**
         * Measures every child at exactly one tile and computes how many rows the tiles need for
         * the available width.
         *
         * @param widthSpec  width measure spec offered by the parent
         * @param heightSpec height measure spec offered by the parent
         */
        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            int tileWidth = dimension(props.getTileWidth() > 0 ? props.getTileWidth() : 120);
            int tileHeight = dimension(props.getTileHeight() > 0 ? props.getTileHeight() : 80);
            int gap = dp(props.getSpacingHorizontal());
            int width = View.MeasureSpec.getMode(widthSpec) == View.MeasureSpec.UNSPECIFIED
                ? Math.max(tileWidth, getMinimumWidth()) : View.MeasureSpec.getSize(widthSpec);
            int contentWidth = Math.max(tileWidth, width - getPaddingLeft() - getPaddingRight());
            // n tiles need n * tile + (n - 1) * gap, so n = (width + gap) / (tile + gap). Example:
            // 360px of content, 120px tiles and an 8px gap give (360 + 8) / (120 + 8) = 2 columns.
            int columns = Math.max(1, (contentWidth + gap) / (tileWidth + gap));
            int rows = (getChildCount() + columns - 1) / columns;
            int childWidthSpec = View.MeasureSpec.makeMeasureSpec(tileWidth, View.MeasureSpec.EXACTLY);
            int childHeightSpec = View.MeasureSpec.makeMeasureSpec(tileHeight, View.MeasureSpec.EXACTLY);
            for (int i = 0; i < getChildCount(); i++) getChildAt(i).measure(childWidthSpec, childHeightSpec);
            int desiredHeight = getPaddingTop() + getPaddingBottom() + rows * tileHeight
                + Math.max(0, rows - 1) * dp(props.getSpacingVertical());
            setMeasuredDimension(resolveSize(width, widthSpec), resolveSize(desiredHeight, heightSpec));
        }
        /**
         * Places the tiles in row-major order. The tile size is taken from the first child, since
         * all children were measured with the same exact spec. With {@code centerHorizontal} the
         * width of a full row ({@code min(columns, count)} tiles) is centered.
         *
         * @param changed whether this view's size or position changed
         * @param left    left edge relative to the parent, in px
         * @param top     top edge relative to the parent, in px
         * @param right   right edge relative to the parent, in px
         * @param bottom  bottom edge relative to the parent, in px
         */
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
    /**
     * Vertical ScrollView of a {@code SimpleTable} that applies {@code maxWidth} and
     * {@code maxHeight} (dp, {@code null} meaning unbounded), so a long table scrolls inside a
     * fixed box instead of growing the screen.
     */
    private final class BoundedTableScroll extends ScrollView {
        private final SimpleTableProps props;
        /**
         * @param context context used to create the scroll view
         * @param props   table props read on every measure pass
         */
        BoundedTableScroll(Context context, SimpleTableProps props) { super(context); this.props = props; }
        /**
         * Caps the specs at the table maximums, when set, before the ScrollView measures its content.
         *
         * @param widthSpec  width measure spec offered by the parent
         * @param heightSpec height measure spec offered by the parent
         */
        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            if (props.getMaxWidth() != null) widthSpec = cap(widthSpec, dimension(props.getMaxWidth()));
            if (props.getMaxHeight() != null) heightSpec = cap(heightSpec, dimension(props.getMaxHeight()));
            super.onMeasure(widthSpec, heightSpec);
        }
        /**
         * Limits a measure spec to {@code limit} px: an {@code EXACTLY} spec inside the limit is kept,
         * anything else becomes {@code AT_MOST} the smaller of the offered size and the limit.
         *
         * @param spec  measure spec received from the parent
         * @param limit maximum size, already converted to px
         * @return the capped spec
         */
        private int cap(int spec, int limit) {
            int size = View.MeasureSpec.getSize(spec);
            int mode = View.MeasureSpec.getMode(spec);
            if (mode == View.MeasureSpec.EXACTLY && size <= limit) return spec;
            return View.MeasureSpec.makeMeasureSpec(mode == View.MeasureSpec.UNSPECIFIED
                ? limit : Math.min(size, limit), View.MeasureSpec.AT_MOST);
        }
    }
    /**
     * Plain password field with an eye button at its end, which shows and masks the text again.
     * Fields with a Material wrapper use the toggle of the wrapper instead.
     */
    private final class PasswordBox extends FrameLayout {
        private final EditText field;
        private final android.widget.ImageButton toggle;
        private boolean revealed;

        PasswordBox(EditText field, int fieldHeight) {
            super(field.getContext());
            this.field = field;
            toggle = new android.widget.ImageButton(field.getContext());
            toggle.setBackground(null);
            toggle.setScaleType(ImageView.ScaleType.CENTER);
            toggle.setOnClickListener(view -> { Haptics.tap(); reveal(!revealed); });
            addView(field, new FrameLayout.LayoutParams(-1, fieldHeight));
            addView(toggle, new FrameLayout.LayoutParams(dp(48), -1, Gravity.END));
            reveal(false);
        }

        /** Shows or masks the text, keeping the cursor where it was. */
        private void reveal(boolean value) {
            revealed = value;
            int start = field.getSelectionStart();
            int end = field.getSelectionEnd();
            field.setTransformationMethod(value
                ? android.text.method.SingleLineTransformationMethod.getInstance()
                : android.text.method.PasswordTransformationMethod.getInstance());
            if (start >= 0 && end >= 0) field.setSelection(start, end);
            toggle.setImageResource(value
                ? com.google.android.material.R.drawable.design_ic_visibility_off
                : com.google.android.material.R.drawable.design_ic_visibility);
            toggle.setContentDescription(value ? "Esconder senha" : "Mostrar senha");
        }

        /** Tints the eye and keeps the text from running under it; called after the field padding is set. */
        void style(ThemeInterface theme) {
            toggle.setImageTintList(ColorStateList.valueOf(color(theme.colors().textSecondary())));
            field.setPaddingRelative(field.getPaddingStart(), field.getPaddingTop(), dp(48), field.getPaddingBottom());
        }
    }
    /** Container supplied by the Activity; receives the root view, and its context creates every widget. */
    private final ViewGroup host;
    /** Native view of each mounted component, by bridge id; also rejects duplicate ids. */
    private final Map<String, View> views = new HashMap<>();
    /**
     * Inner EditText of each Input; for decorated inputs {@link #views} holds the TextInputLayout wrapper
     * instead, and for plain password inputs, the {@link PasswordBox}.
     */
    private final Map<String, EditText> inputFields = new HashMap<>();
    /** Material wrappers of the inputs whose variant is not {@code PLAIN}. */
    private final Map<String, com.google.android.material.textfield.TextInputLayout> inputLayouts = new HashMap<>();
    /** Mounted component of each id, used by {@link #applyTheme} and {@link #setValue} to know how to treat a view. */
    private final Map<String, Component> components = new HashMap<>();
    /** Reactive list blocks, by {@code ForEach} id. */
    private final Map<String, ListBlock> listBlocks = new HashMap<>();
    /** Subscriptions to close and listeners to remove when a component is discarded or the bridge closes. */
    private final Map<String, List<Runnable>> componentCleanup = new HashMap<>();
    /** Popup window of each mounted Modal, by bridge id. */
    private final Map<String, android.app.Dialog> modalWindows = new HashMap<>();
    /** Row container of each SimpleTable, rebuilt by {@link #populateSimpleTable}. */
    private final Map<String, LinearLayout> tableRows = new HashMap<>();
    /** Selected item of each SimpleTable; compared by identity when the rows are painted. */
    private final Map<String, Object> tableSelection = new HashMap<>();
    /** Anchor views of the reactive lists (identity set), skipped when spacing is applied. */
    private final Set<View> listAnchors = Collections.newSetFromMap(new IdentityHashMap<>());
    /** Event sink given to {@link #mount}; {@code null} before mounting and after {@link #close}, so late native callbacks are dropped. */
    private Consumer<Event> events;
    /**
     * Ids being written by {@link #setValue}. Native listeners ignore changes for these ids, so a
     * value pushed by the runtime does not come back as a user {@code change} event (feedback loop).
     */
    private final Set<String> updating = new HashSet<>();
    /**
     * Creates a bridge that renders into {@code host}. Nothing is created until {@link #mount}.
     *
     * @param host container (normally the Activity's root FrameLayout) that will receive the root
     *             view; {@link #mount} and {@link #close} remove all of its children
     */
    public AndroidNativeBridge(ViewGroup host) { this.host = host; }
    /**
     * Fails fast when a bridge command arrives outside the Android main thread. Views may only be
     * touched on that thread; checking here gives a clear error instead of a later
     * {@code CalledFromWrongThreadException} or a corrupted view state.
     *
     * @throws IllegalStateException when called from any other thread
     */
    private void checkThread() {
        if (Looper.myLooper() != Looper.getMainLooper())
            throw new IllegalStateException("The bridge must run on the Android UI thread");
    }
    /**
     * Applies the props of a {@code Text} component to its native TextView.
     *
     * @param view  native view created for the component
     * @param text  component whose props are applied
     * @param theme theme that provides the fallbacks
     */
    private void styleText(TextView view, Text text, ThemeInterface theme) {
        styleTextView(view, text.props(), theme);
    }
    /**
     * Shared text styling for TextView-based widgets (Text, Checkbox label, Select rows). Reactive
     * states (font size, color, weight) win over the static values. Fallbacks: size becomes the
     * theme {@code body} size; color follows the tone ({@code PRIMARY} uses {@code textPrimary},
     * {@code SECONDARY} and {@code DISABLED} use {@code textSecondary}, {@code INVERTED} uses the
     * theme {@code background}); the font family comes from the theme or the system default.
     * Explicit sizes go through {@link ScaleProvider#scale}, which is 1.0 on Android (see
     * {@code MegalodonteActivity}); {@link TextView#setTextSize(float)} interprets the value as sp.
     * Centering is only switched on, never off, so a restyle cannot undo it.
     *
     * @param view  view to style
     * @param props text props to apply
     * @param theme theme that provides the fallbacks
     */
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
    /**
     * Renders a component tree into the host, replacing any tree mounted before. The previous
     * tree is closed first (subscriptions, listeners, views), the host is painted with the theme
     * background (layouts are transparent by default) and the root view is added filling the host.
     *
     * @param root   root component of the screen
     * @param events sink that receives the native {@code click}, {@code change} and
     *               {@code keyboardAction} events, always on the main thread
     * @throws IllegalStateException    when called outside the main thread
     * @throws IllegalArgumentException when the tree has an unsupported component, a misplaced
     *                                  {@code ForEach} or a duplicate id
     */
    @Override public void mount(Component root, Consumer<Event> events) {
        checkThread();
        close();
        this.events = events;
        host.setBackgroundColor(color(ThemeManager.theme().colors().background()));
        host.addView(create(root), new ViewGroup.LayoutParams(-1, -1));
    }
    /**
     * Creates the native view of a component and, recursively, of its children. Mapping: Text to
     * TextView; Button to {@link android.widget.Button}; Input to EditText, wrapped in a Material
     * TextInputLayout unless the variant is {@code PLAIN}; Checkbox to CheckBox; Switch to
     * MaterialSwitch; Select to Spinner or AutoCompleteTextView; DatePicker to EditText plus
     * DatePickerDialog; Modal to a Dialog window plus a hidden View; PullToRefresh to a SwipeRefreshLayout; Card, Stack, Show, Clickable, Swipeable and Canva to FrameLayouts;
     * Column/Row to LinearLayout; FlowRow and GridFlow to custom ViewGroups; Scroll to ScrollView;
     * SimpleTable to nested scroll views; Image and ResourceIcon to ImageView; shapes to a View
     * with a GradientDrawable background.
     * <p>The view is registered under the component's bridge id (also set as the view tag), and
     * the subscriptions created here are stored in {@link #componentCleanup}. Reactive style
     * states can change on any thread, so restyles run directly on the main thread and are posted
     * to the view otherwise.</p>
     *
     * @param component component to render
     * @return the native view; its LayoutParams carry the size the component asked for, which the
     *         parent reads in {@link #linearParams} or in the FrameLayout-based containers
     * @throws IllegalArgumentException for an unsupported component, a {@code ForEach} that is not
     *                                  a direct child of a Column or Row, or a duplicate bridge id
     */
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
            if (button.props().getBorderColorState() != null) {
                Subscription borderSubscription = button.props().getBorderColorState().observe(value -> restyleButton.run());
                cleanup.add(borderSubscription::close);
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
            // -1 is MATCH_PARENT and -2 WRAP_CONTENT; a negative height prop means "size to content".
            nativeButton.setLayoutParams(new ViewGroup.LayoutParams(button.props().isFillWidth() ? -1 : -2,
                    button.props().getHeight() < 0 ? -2 : dp(button.props().getHeight())));
            // The runtime runs the click handler synchronously; restyling afterwards picks up props the
            // handler changed without a reactive state (for example a new variant).
            nativeButton.setOnClickListener(v -> {
                if (events != null) {
                    Haptics.tap();
                    events.accept(new Event(button.bridgeId(), "click"));
                    styleButton(nativeButton, button.props(), ThemeManager.theme());
                }
            });
            if (button.hasLongPress()) {
                // Haptics gives the vibration; Android's own would play together with it.
                nativeButton.setHapticFeedbackEnabled(false);
                // Returning true skips the click on release.
                nativeButton.setOnLongClickListener(v -> {
                    if (events == null || !button.dispatchLongPress()) return false;
                    Haptics.perform(Haptics.Type.LONG_PRESS);
                    return true;
                });
            }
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
        } else if (component instanceof PullToRefresh pull) {
            view = createPullToRefresh(pull);
        } else if (component instanceof Modal modal) {
            android.app.Dialog window = createModalWindow(modal);
            modalWindows.put(modal.bridgeId(), window);
            cleanup.add(() -> { modalWindows.remove(modal.bridgeId()); window.dismiss(); });
            // The content lives in its own window; this only marks the place in the screen tree.
            view = new View(host.getContext());
            view.setVisibility(View.GONE);
            view.setLayoutParams(new ViewGroup.LayoutParams(0, 0));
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
            int stackWidth = -2, stackHeight = -2;
            for (Stack.Placement placement : stack.placements()) {
                View childView = create(placement.component());
                ViewGroup.LayoutParams requested = childView.getLayoutParams();
                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    requested == null ? -2 : requested.width,
                    requested == null ? -2 : requested.height);
                // Column, Row and Container keep their size only in the props.
                if (placement.component() instanceof LinearComponent childLayout) {
                    if (params.width == -2) params.width = dimension(childLayout.props().getWidth());
                    if (params.height == -2) params.height = dimension(childLayout.props().getHeight());
                }
                // Content that fills makes the stack fill too, so it also works inside another Stack.
                if (placement.corner() == null
                        && (placement.component() instanceof LinearComponent || placement.component() instanceof Stack)) {
                    if (params.width == -1) stackWidth = -1;
                    if (params.height == -1) stackHeight = -1;
                }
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
            frame.setLayoutParams(new ViewGroup.LayoutParams(stackWidth, stackHeight));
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
                surface.setOnClickListener(ignored -> { Haptics.tap(); canva.props().getOnClick().run(); });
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
                // x/y are dp offsets that may be fractional, so they are multiplied by the density directly.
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
            // Material widgets require a Material3 theme; the host is a plain Activity, so the
            // decorated field gets a themed context of its own.
            Context fieldContext = decorated
                ? new ContextThemeWrapper(host.getContext(), com.google.android.material.R.style.Theme_Material3_DayNight_NoActionBar)
                : host.getContext();
            EditText field = decorated
                ? new com.google.android.material.textfield.TextInputEditText(fieldContext)
                : new EditText(fieldContext);
            field.setInputType(InputType.TYPE_CLASS_TEXT | (input.password() ? InputType.TYPE_TEXT_VARIATION_PASSWORD : 0)
                | (input.multiline() ? InputType.TYPE_TEXT_FLAG_MULTI_LINE : 0));
            field.setSingleLine(!input.multiline());
            // setSingleLine replaces the mask that the password input type had installed.
            if (input.password())
                field.setTransformationMethod(android.text.method.PasswordTransformationMethod.getInstance());
            field.setText(input.value());
            field.setEnabled(!input.props.isDisabled());
            if (!input.props.isEditable()) field.setKeyListener(null);
            int imeAction = imeAction(input);
            field.setImeOptions(imeAction);
            // Only afterTextChanged matters: it forwards the full text as a "change" event, except while
            // setValue writes the runtime's own value (updating), which would otherwise echo back.
            TextWatcher watcher = new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
                @Override public void onTextChanged(CharSequence text, int start, int before, int count) { }
                @Override public void afterTextChanged(Editable value) {
                    if (events != null && !updating.contains(input.bridgeId())) events.accept(new Event(input.bridgeId(), "change", value.toString()));
                }
            };
            field.addTextChangedListener(watcher);
            // A hardware Enter arrives as IME_ACTION_NONE; in single-line fields it is treated as the
            // configured action, in multiline fields it keeps inserting a new line. The runtime receives a
            // Runnable with the native default (move focus or hide the keyboard) and decides whether to
            // run it (Input.dispatchKeyboardAction).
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
                if (input.password())
                    layout.setEndIconMode(com.google.android.material.textfield.TextInputLayout.END_ICON_PASSWORD_TOGGLE);
                inputLayouts.put(input.bridgeId(), layout);
                view = layout;
            } else {
                field.setHint(input.props.getPlaceholder());
                // A fixed or filling height belongs to the box, so the field follows it.
                view = input.password()
                    ? new PasswordBox(field, input.props.getHeight() >= -1 ? -1 : -2) : field;
            }
            // Width keeps the negative sentinels (-1 fill, -2 wrap). Height -1 fills; other negative
            // values wrap, except a multiline field without min/max height, which gets 120dp so it does
            // not collapse to a single line.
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
                if (events != null && !updating.contains(checkbox.bridgeId())) {
                    Haptics.tap();
                    events.accept(new Event(checkbox.bridgeId(), "change", value));
                }
            });
            cleanup.add(() -> field.setOnCheckedChangeListener(null));
            view = field;
        } else if (component instanceof Switch toggle) {
            // MaterialSwitch needs a Material3 theme, which the plain host Activity does not provide.
            Context toggleContext = new ContextThemeWrapper(host.getContext(),
                com.google.android.material.R.style.Theme_Material3_DayNight_NoActionBar);
            com.google.android.material.materialswitch.MaterialSwitch field =
                new com.google.android.material.materialswitch.MaterialSwitch(toggleContext);
            field.setText(toggle.accessibleLabel());
            field.setContentDescription(toggle.accessibleLabel());
            field.setChecked(Boolean.TRUE.equals(toggle.state().get()));
            field.setOnCheckedChangeListener((button, value) -> {
                if (events != null && !updating.contains(toggle.bridgeId())) {
                    Haptics.tap();
                    events.accept(new Event(toggle.bridgeId(), "change", value));
                }
            });
            cleanup.add(() -> field.setOnCheckedChangeListener(null));
            styleSwitch(field, toggle, ThemeManager.theme());
            view = field;
        } else if (component instanceof ProgressBar progress) {
            android.widget.ProgressBar field = new android.widget.ProgressBar(host.getContext(), null, android.R.attr.progressBarStyleHorizontal);
            // Progress is a percentage; the value arrives through setValue and the tint through applyTheme.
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
            // Show stacks the branches built so far; setChildren adds the other one when it is first
            // needed and setValue switches their visibility.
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
                layout.setOnClickListener(v -> { Haptics.tap(); container.props().getOnClick().run(); });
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
    /**
     * Wraps content in a clickable surface with a ripple drawn over it. The surface copies the
     * child's requested size (a layout's own fill props when the child is a Column/Row). The
     * ripple is the theme {@code textPrimary} at alpha {@code 0x1F} (about 12%), masked by a copy
     * of the child's background so rounded corners clip it, or by a full rectangle when the child
     * has no shape. Accessibility services see a Button. Clicks call
     * {@code Clickable.performClick()} directly instead of going through the event sink. The
     * ripple color is computed once, so a later theme change does not update it.
     *
     * @param clickable component that declares the content, the enabled flag and the action
     * @return the clickable FrameLayout that contains the child view
     */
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
            /**
             * Announces the surface as a Button, so screen readers say it can be activated.
             *
             * @param host view being described
             * @param info node filled by the platform, then given the Button class name
             */
            @Override public void onInitializeAccessibilityNodeInfo(View host,
                    android.view.accessibility.AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(android.widget.Button.class.getName());
            }
        });
        surface.setOnClickListener(ignored -> { Haptics.tap(); clickable.performClick(); });
        return surface;
    }
    /**
     * Creates the window of a Modal, still hidden. Android calls {@code cancel()} for a tap
     * outside and for Back; here it only changes the state, which then closes the window.
     *
     * @param modal component that declares the content and the visibility state
     * @return the window, up to 560dp wide and at least 24dp from the screen edges
     */
    private android.app.Dialog createModalWindow(Modal modal) {
        android.app.Dialog window = new android.app.Dialog(host.getContext()) {
            /** Reports the user's dismissal instead of closing the window by itself. */
            @Override public void cancel() { if (events != null) modal.dismiss(); }
        };
        window.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        FrameLayout surface = new FrameLayout(host.getContext());
        surface.addView(create(modal.content()), new FrameLayout.LayoutParams(-1, -2));
        window.setContentView(surface);
        window.setCanceledOnTouchOutside(true);
        android.view.Window frame = window.getWindow();
        frame.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        frame.addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        frame.setDimAmount(0.5f);
        int available = host.getResources().getDisplayMetrics().widthPixels - dp(48);
        frame.setLayout(Math.min(available, dp(560)), -2);
        return window;
    }
    /**
     * Wraps content in Android's SwipeRefreshLayout. It fills its parent, and the content fills it.
     *
     * @param pull component that declares the content, the state and the callback
     * @return the native area, with the spinner in the theme colors
     */
    private View createPullToRefresh(PullToRefresh pull) {
        SwipeRefreshLayout area = new SwipeRefreshLayout(host.getContext());
        area.addView(create(pull.content()), new ViewGroup.LayoutParams(-1, -1));
        area.setLayoutParams(new ViewGroup.LayoutParams(-1, -1));
        // Android only looks at the direct child; here the Scroll may be deeper.
        area.setOnChildScrollUpCallback((parent, child) -> child != null && isScrolledDown(child));
        area.setOnRefreshListener(() -> {
            if (events == null) return;
            pull.refresh();
            // Android shows the spinner by itself; without a change in the state nothing would hide it.
            area.setRefreshing(Boolean.TRUE.equals(pull.refreshing().get()));
        });
        stylePullToRefresh(area, ThemeManager.theme());
        return area;
    }

    /**
     * Tells whether some visible scroll area in the tree is away from its top.
     *
     * @param view root of the tree to check
     * @return {@code true} when dragging down must scroll instead of refreshing
     */
    private static boolean isScrolledDown(View view) {
        if (view.getVisibility() != View.VISIBLE) return false;
        if (view.canScrollVertically(-1)) return true;
        if (view instanceof ViewGroup group)
            for (int i = 0; i < group.getChildCount(); i++)
                if (isScrolledDown(group.getChildAt(i))) return true;
        return false;
    }

    /**
     * Colors the refresh spinner: primary color over the surface color.
     *
     * @param area  native area
     * @param theme theme to apply
     */
    private void stylePullToRefresh(SwipeRefreshLayout area, ThemeInterface theme) {
        area.setColorSchemeColors(color(theme.colors().primary()));
        area.setProgressBackgroundColorSchemeColor(color(theme.colors().surface()));
    }
    /**
     * Wraps content in a surface that recognizes horizontal swipes. While dragging, the child
     * follows the finger with resistance ({@link Swipeable#dragOffset}); on release it slides back in 180 ms. A swipe is
     * reported when the horizontal distance reaches {@code thresholdDp}, with
     * {@code performSwipe(true)} for a leftward swipe. The system touch slop separates taps and
     * vertical scrolling from a drag; once a horizontal drag starts the parents are asked not to
     * intercept, so an enclosing Scroll does not steal the gesture. Children are clipped so the
     * translated content does not paint over neighbours.
     *
     * @param swipeable component that declares the content, the threshold and the swipe action
     * @return the FrameLayout that handles the gesture
     */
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
            /**
             * @param event touch event about to reach the content
             * @return {@code true} once a horizontal drag is recognized, taking the gesture from the content
             */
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

            /**
             * Handles the drag after interception, or when the content did not consume the touch:
             * moves the child, and on up or cancel animates it back. Only an {@code ACTION_UP} past the
             * threshold fires the swipe; a cancel never does.
             *
             * @param event touch event for this surface
             * @return {@code true} for the events handled here
             */
            @Override public boolean onTouchEvent(MotionEvent event) {
                float dx = event.getX() - downX;
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN -> { downX = event.getX(); downY = event.getY(); dragging = false; return true; }
                    case MotionEvent.ACTION_MOVE -> {
                        if (!dragging && Math.abs(dx) > touchSlop) {
                            dragging = true;
                            getParent().requestDisallowInterceptTouchEvent(true);
                        }
                        if (dragging) child.setTranslationX(Swipeable.dragOffset(dx, threshold));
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
    /**
     * Renders a {@code ForEach} inline in its parent layout. An invisible, zero-size anchor
     * ({@code GONE}) marks where the block starts; the item views are then added directly to the
     * parent, without a wrapper view, so they take part in the parent's spacing, weights and
     * alignment like any other child.
     *
     * @param layout    native layout of the parent Column or Row
     * @param container parent component, used for the child params and the spacing
     * @param forEach   reactive list whose current components are rendered
     * @throws IllegalArgumentException when another list with the same id is already mounted
     */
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
    /**
     * Replaces the items of a mounted reactive list. The previous components are discarded
     * (subscriptions and registry entries), their views removed, the new views inserted right
     * after the anchor in order, and the spacing of the whole parent recomputed, since the first
     * visible item may have changed. For a {@code Show}, only adds the branches not mounted yet.
     *
     * @param componentId id of the mounted {@code ForEach} or {@code Show}
     * @param children    new components in display order; copied, so {@code null} elements are rejected
     * @throws IllegalStateException    when called outside the main thread
     * @throws IllegalArgumentException when {@code componentId} is not a mounted reactive list or {@code Show}
     */
    @Override public void setChildren(String componentId, List<Component> children) {
        checkThread();
        if (components.get(componentId) instanceof Show) {
            ViewGroup group = (ViewGroup) views.get(componentId);
            for (Component branch : children) {
                if (!views.containsKey(branch.bridgeId()))
                    group.addView(create(branch), new FrameLayout.LayoutParams(-1, -2));
            }
            return;
        }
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
    /**
     * Computes the LinearLayout params of a child of a Column or Row. Size precedence: a child
     * layout's own width/height props (fill, fixed dp or wrap); Scroll and Show fill the width of
     * a Column; otherwise the size the child view asked for in {@link #create}. Spacers use their
     * percent as weight, or weight 1 when flexible, or their fixed size in dp on the main axis.
     *
     * @param container parent Column or Row; a Row makes the main axis horizontal
     * @param child     component being added
     * @param childView native view already created for {@code child}
     * @return params ready for {@code addView}
     */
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
        // "Fill" on the main axis means "take the remaining space": MATCH_PARENT there would take the
        // whole parent and push later siblings out, so Android expresses it as size 0 plus weight 1.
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
    /**
     * Applies the container spacing as margins between children: the first child gets no leading
     * margin, each following one a top margin (Column) or start margin (Row) of {@code spacing} dp.
     * List anchors are skipped so they never count as the first item. Children hidden with
     * {@code GONE} (for example a false Show) still count.
     *
     * @param layout     layout whose children are updated
     * @param spacing    gap between children, in dp
     * @param horizontal {@code true} for a Row
     */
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
    /**
     * Forgets a component subtree that leaves the screen: walks the children (and the items of a
     * {@code ForEach}, dropping its list block and anchor), removes the registry entries and runs
     * the cleanup actions (subscriptions, listeners). The views are not removed from their parent;
     * the caller does that.
     *
     * @param component root of the subtree being removed
     */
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
    /**
     * Converts density-independent pixels to physical pixels, rounding to the nearest pixel.
     * Example: 16dp at density 2.75 is 44px.
     *
     * @param value size in dp
     * @return size in px
     */
    private int dp(int value) { return Math.round(value * host.getResources().getDisplayMetrics().density); }
    /**
     * Converts a size prop to a LayoutParams value. Negative values pass through unchanged because
     * props use the Android sentinels ({@code -1} MATCH_PARENT for fill, {@code -2} WRAP_CONTENT);
     * other values are rounded to whole dp and converted, e.g. 12.6 becomes {@code dp(13)}.
     *
     * @param value size in dp, or a negative sentinel
     * @return size in px, or the sentinel
     */
    private int dimension(double value) { return value < 0 ? (int) value : dp((int) Math.round(value)); }
    /**
     * Parses a color with the shared CSS rules; see {@link AndroidColors}.
     *
     * @param value CSS-like color string
     * @return the ARGB color
     * @throws IllegalArgumentException when the color is not recognized
     */
    private int color(String value) { return AndroidColors.parse(value); }
    /**
     * Describes this backend to the runtime: name {@code android}, the current contract version
     * and the capabilities it declares.
     *
     * @return the Android backend contract
     */
    @Override public BackendContract contract() {
        return new BackendContract("android", BackendContract.CURRENT_VERSION,
            Set.of(Capability.TEXT, Capability.BUTTON, Capability.CONTAINER, Capability.REACTIVE_STATE, Capability.THEME_TOKENS,
                Capability.INPUT, Capability.CHECKBOX, Capability.SWITCH, Capability.PROGRESS, Capability.ROW, Capability.COLUMN,
                Capability.SCROLL, Capability.CONDITIONAL_RENDERING, Capability.SPACING, Capability.LIST_RENDERING,
                Capability.IMAGE));
    }
    /**
     * Restyles every mounted view with a new theme without recreating the tree, so typed text,
     * selection and scroll positions are kept. The host background is repainted and each view is
     * restyled according to its component (inputs with their boxes and icons, switches, selects,
     * date pickers, shapes, cards, canvases, flow rows, tables with their rows rebuilt, buttons,
     * texts, checkboxes, menu bars, layout backgrounds, progress tint). Other TextViews only get
     * the theme font family. Not restyled: the Clickable ripple, CircleIndicator colors and the
     * button icon tint.
     *
     * @param theme theme to apply
     * @throws IllegalStateException when called outside the main thread
     */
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
            if (component instanceof PullToRefresh) {
                stylePullToRefresh((SwipeRefreshLayout) view, theme);
                return;
            }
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
    /**
     * Shows {@code text} in a field, with the cursor at its end. Only the part that differs is
     * replaced: {@code setText} would restart the keyboard connection, and the keys typed until it
     * comes back would be lost, which happens when a mask rewrites the text at every key.
     *
     * @param field native field
     * @param text  text to show
     */
    private static void replaceText(EditText field, String text) {
        Editable current = field.getText();
        int length = current.length();
        if (TextUtils.equals(current, text)) return;
        int start = 0;
        int limit = Math.min(length, text.length());
        while (start < limit && current.charAt(start) == text.charAt(start)) start++;
        int end = 0;
        while (end < limit - start && current.charAt(length - 1 - end) == text.charAt(text.length() - 1 - end)) end++;
        current.replace(start, length - end, text, start, text.length() - end);
        field.setSelection(field.length());
    }

    /**
     * Writes a runtime value into a mounted native control. Supported pairs: Input with a
     * {@code String} (skipped when equal, so the cursor is not reset while typing, otherwise the
     * cursor goes to the end); Checkbox and Switch with a {@code Boolean} ({@code null} is false);
     * ProgressBar with an {@code Integer} clamped to 0..100; Show with a {@code Boolean} (switches
     * between its branches and hides the container when there is no "else" branch); spacers with
     * an {@code Integer} size in dp (ignored for flexible spacers). While writing, the id is kept
     * in {@link #updating} so the native listeners do not report the change back.
     *
     * @param id    bridge id of the mounted component
     * @param value new value
     * @throws IllegalStateException    outside the main thread, or when an Input has no native field
     * @throws IllegalArgumentException when the id is unknown or the value type does not match the component
     */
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
                replaceText(field, text);
            } else if (component instanceof Checkbox && (value == null || value instanceof Boolean))
                ((CheckBox) view).setChecked(Boolean.TRUE.equals(value));
            else if (component instanceof Switch && (value == null || value instanceof Boolean))
                ((com.google.android.material.materialswitch.MaterialSwitch) view).setChecked(Boolean.TRUE.equals(value));
            else if (component instanceof ProgressBar && (value == null || value instanceof Integer))
                ((android.widget.ProgressBar) view).setProgress(value == null ? 0 : Math.max(0, Math.min(100, (Integer) value)));
            else if (component instanceof Show show && (value == null || value instanceof Boolean)) {
                Component active = Boolean.TRUE.equals(value) ? show.trueContent() : show.falseContent().orElse(null);
                for (Component branch : show.children())
                    views.get(branch.bridgeId()).setVisibility(branch == active ? View.VISIBLE : View.GONE);
                view.setVisibility(active != null ? View.VISIBLE : View.GONE);
            } else if (component instanceof Modal && (value == null || value instanceof Boolean)) {
                android.app.Dialog window = modalWindows.get(id);
                if (!Boolean.TRUE.equals(value)) window.dismiss();
                // Android refuses a window of an Activity that is ending.
                else if (!(host.getContext() instanceof android.app.Activity activity && activity.isFinishing())) window.show();
            } else if (component instanceof PullToRefresh && (value == null || value instanceof Boolean)) {
                ((SwipeRefreshLayout) view).setRefreshing(Boolean.TRUE.equals(value));
            } else if (value instanceof Integer size && (component instanceof megalodonte.components.SpacerVertical || component instanceof megalodonte.components.SpacerHorizontal)) {
                ViewGroup.LayoutParams params = view.getLayoutParams();
                if (component instanceof megalodonte.components.SpacerVertical space && !space.flexible) params.height = dp(Math.max(0, size));
                if (component instanceof megalodonte.components.SpacerHorizontal space && !space.flexible) params.width = dp(Math.max(0, size));
                view.setLayoutParams(params);
            } else throw new IllegalArgumentException("Invalid property update for " + component.getClass().getSimpleName());
        } finally { updating.remove(id); }
    }
    /**
     * Replaces the text of a mounted {@code Text}; its style is kept.
     *
     * @param id    bridge id of the Text
     * @param value new text
     * @throws IllegalStateException    when called outside the main thread
     * @throws IllegalArgumentException when the id is not a mounted Text
     */
    @Override public void setText(String id, String value) {
        checkThread();
        View view = views.get(id);
        if (!(components.get(id) instanceof Text) || !(view instanceof TextView))
            throw new IllegalArgumentException("Not a mounted Text: " + id);
        ((TextView) view).setText(value);
    }
    /**
     * Releases the mounted tree: drops the event sink first (late native callbacks are ignored),
     * runs every cleanup action, clears the registries, removes the click listeners and removes all
     * views from the host. AdapterViews are skipped because {@code setOnClickListener} throws on
     * them. Calling it again is harmless; {@link #mount} calls it before rendering.
     *
     * @throws IllegalStateException when called outside the main thread
     */
    @Override public void close() {
        checkThread();
        events = null;
        List.copyOf(componentCleanup.values()).forEach(runs -> runs.forEach(Runnable::run));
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
    /**
     * Colors a MaterialSwitch: track in the theme {@code primary} when on and {@code secondary}
     * when off, thumb in the theme {@code surface} in both states, label in the props text color
     * (resolved against the theme), size from props or the theme {@code body} size, theme font
     * family. Reactive font states are not observed for switches.
     *
     * @param toggle    native switch
     * @param component Switch component whose props are applied
     * @param theme     theme that provides the colors
     */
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

    /**
     * Creates the native control of a {@code Select} and binds it to {@code select.state} in both
     * directions. A searchable select uses an AutoCompleteTextView that filters the options while
     * typing (threshold 0 and a tap open the full list); picking an option sets the state, while
     * free text that matches no option is not stored. Otherwise a {@code BoundedSpinner} is used,
     * with an adapter that styles the selected row and the dropdown rows like a Text. State values
     * that are not among the options leave the Spinner where it is.
     *
     * @param select  component with the options, state and props
     * @param cleanup list that receives the subscriptions and listener removals
     * @return the Spinner or AutoCompleteTextView
     */
    private View createSelect(Select select, List<Runnable> cleanup) {
        SelectProps props = select.props;
        Context context = host.getContext();
        View control;
        if (props.isSearchable()) {
            AutoCompleteTextView field = new AutoCompleteTextView(context);
            ArrayAdapter<String> adapter = new ArrayAdapter<>(context,
                android.R.layout.simple_dropdown_item_1line, select.options);
            field.setAdapter(adapter);
            // Threshold 0 lets the dropdown open before any character is typed.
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
                /**
                 * Styles the row shown inside the closed Spinner with the select's text props.
                 *
                 * @param position option index
                 * @param reused   row view recycled by the Spinner, or {@code null}
                 * @param parent   Spinner that hosts the row
                 * @return the styled row
                 */
                @Override public View getView(int position, View reused, ViewGroup parent) {
                    View row = super.getView(position, reused, parent);
                    if (row instanceof TextView label) styleTextView(label, props, ThemeManager.theme());
                    return row;
                }
                /**
                 * Styles each row of the open dropdown with the select's text props.
                 *
                 * @param position option index
                 * @param reused   row view recycled by the list, or {@code null}
                 * @param parent   dropdown list that hosts the row
                 * @return the styled row
                 */
                @Override public View getDropDownView(int position, View reused, ViewGroup parent) {
                    View row = super.getDropDownView(position, reused, parent);
                    if (row instanceof TextView label) styleTextView(label, props, ThemeManager.theme());
                    return row;
                }
            };
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinner.setAdapter(adapter);
            spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                /**
                 * Keeps the state unchanged when the Spinner loses its selection.
                 *
                 * @param parent the Spinner
                 */
                @Override public void onNothingSelected(AdapterView<?> parent) { }
                /**
                 * Copies the chosen option into the state, skipping equal values to avoid a redundant
                 * notification. The Spinner also calls this for its initial selection after layout.
                 *
                 * @param parent   the Spinner
                 * @param row      row view that was selected
                 * @param position option index
                 * @param id       adapter row id (equal to the position for ArrayAdapter)
                 */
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

    /**
     * Applies SelectProps to a Spinner or AutoCompleteTextView: enabled flag, fill width,
     * fixed height (dp), minimum and maximum width, padding and background. Padding sides follow
     * the props order (top, right, bottom, left); a negative side keeps the current padding. A
     * GradientDrawable background is only built when some background or border prop is set, with
     * the theme {@code surface}, {@code radiusMd}, border width and border color as fallbacks.
     * Spinners always get their own thin chevron (10 x 6dp, 1dp stroke, text color) layered at
     * the end with a 12dp inset, and at least 36dp of right padding so the text never runs under
     * it. The AutoCompleteTextView gets the text style here; Spinner rows are styled by the adapter.
     *
     * @param view  native select control
     * @param props select props to apply
     * @param theme theme that provides the fallbacks
     */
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

                /**
                 * Draws a "V" chevron 10dp wide and 6dp tall centered in the bounds.
                 *
                 * @param canvas canvas of the Spinner background
                 */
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

                /** @param alpha chevron opacity from 0 to 255 */
                @Override
                public void setAlpha(int alpha) { paint.setAlpha(alpha); }

                /** @param colorFilter filter applied to the chevron stroke, or {@code null} */
                @Override
                public void setColorFilter(android.graphics.ColorFilter colorFilter) { paint.setColorFilter(colorFilter); }

                /** @return translucent, since only the stroke is painted */
                @Override
                public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }

                /** @return a 20dp box, so the LayerDrawable reserves room for the chevron */
                @Override
                public int getIntrinsicWidth() { return dp(20); }

                /** @return a 20dp box, matching the intrinsic width */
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

    /**
     * Creates a DatePicker as an EditText bound to {@code component.state}, which stores the date
     * as ISO text ({@code yyyy-MM-dd}). The field shows the date with the props formatter (ISO when
     * none); a state that does not parse is shown as is. When the props carry a
     * {@code LocalDate} value state, it is kept in sync in both directions and its initial value
     * wins. Editable pickers parse the typed text with the formatter when the field loses focus
     * (invalid text is reverted) and open the dialog on long press; read-only pickers are not
     * focusable and open the native DatePickerDialog on tap, starting at the current date or today.
     *
     * @param component DatePicker component with the state and props
     * @param cleanup   list that receives the subscriptions and listener removals
     * @return the EditText that displays the date
     */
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
            // DatePickerDialog months are 0-based (January = 0) while LocalDate months are 1-based.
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

    /**
     * Applies DatePickerProps to the field: placeholder, font size (props or theme {@code body}),
     * text color (props or tone), placeholder color, fixed width and height in dp, padding (props
     * order top, right, bottom, left; negative keeps the current side) and, when any background or
     * border prop is set, a GradientDrawable with the theme fallbacks.
     *
     * @param field native field of the date picker
     * @param props date picker props to apply
     * @param theme theme that provides the fallbacks
     */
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

    /**
     * Applies layout padding props, converting dp to px. Props list the sides as top, right,
     * bottom, left; Android's {@code setPadding} takes left, top, right, bottom.
     *
     * @param view  view that receives the padding
     * @param props layout props with the padding sides in dp
     */
    private void applyLayoutPadding(View view, megalodonte.props.LayoutProps<?> props) {
        int[] sides = props.getPaddingSides(); // top, right, down, left
        view.setPadding(dp(sides[3]), dp(sides[0]), dp(sides[1]), dp(sides[2]));
    }

    /**
     * Keeps a Scroll's vertical position (dp) in its State and restores it after layout.
     * Scroll events convert px back to dp, so the stored value does not depend on the density.
     *
     * @param field    native scroll view
     * @param position state with the position in dp; {@code null} disables the binding
     */
    private void bindScrollPosition(ScrollView field, megalodonte.base.state.State<Integer> position) {
        if (position == null) return;
        float density = host.getResources().getDisplayMetrics().density;
        field.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            /**
             * Restores the saved position after the first layout, when the content height is known, and
             * then removes itself so later layouts do not jump back.
             *
             * @param view      the scroll view
             * @param left      new left edge, in px (unused)
             * @param top       new top edge, in px (unused)
             * @param right     new right edge, in px (unused)
             * @param bottom    new bottom edge, in px (unused)
             * @param oldLeft   previous left edge, in px (unused)
             * @param oldTop    previous top edge, in px (unused)
             * @param oldRight  previous right edge, in px (unused)
             * @param oldBottom previous bottom edge, in px (unused)
             */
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
     *
     * @param scroll scrolling view that must clip its own content
     */
    private static void clipToOwnBounds(View scroll) {
        scroll.setOutlineProvider(android.view.ViewOutlineProvider.BOUNDS);
        scroll.setClipToOutline(true);
    }

    /**
     * Paints a solid or dashed border; widths and dash lengths are in dp.
     *
     * @param drawable shape that receives the stroke
     * @param width    border width in dp
     * @param color    ARGB border color
     * @param props    props that say whether the border is dashed and give dash and gap lengths
     */
    private void stroke(GradientDrawable drawable, int width, int color, megalodonte.props.DashedBorder<?> props) {
        if (props.isBorderDashed())
            drawable.setStroke(dp(width), color, dp(props.getBorderDash()), dp(props.getBorderGap()));
        else drawable.setStroke(dp(width), color);
    }

    /**
     * Paints the background of a Rectangle, Square or Circle: an oval or a rounded rectangle
     * (radius in dp), filled with the gradient or the color (theme {@code hover} when none), and a
     * border when a width, a color or a dashed style is set (at least 1px wide by default, theme
     * {@code border} color).
     *
     * @param view  shape view
     * @param props shape props to apply
     * @param oval  {@code true} for a Circle
     * @param theme theme that provides the fallbacks
     */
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
    /**
     * Paints a shared LinearGradient into a native GradientDrawable.
     *
     * @param drawable shape that receives the gradient
     * @param gradient color stops (evenly spaced) and angle
     */
    private void paintGradient(GradientDrawable drawable, megalodonte.common_platform.LinearGradient gradient) {
        List<String> stops = gradient.colors();
        int[] colors = new int[stops.size()];
        for (int i = 0; i < colors.length; i++) colors[i] = color(stops.get(i));
        drawable.setOrientation(gradientOrientation(gradient.angle()));
        drawable.setColors(colors);
    }
    /**
     * Maps a gradient angle to a native orientation. Angles follow the math convention,
     * counterclockwise from left-to-right: 0 is left to right, 90 bottom to top, 180 right to left,
     * 270 top to bottom (unlike CSS, where 0deg points up). Only multiples of 45 are supported;
     * any other angle falls back to left to right.
     *
     * @param angle angle in degrees
     * @return the matching GradientDrawable orientation
     */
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

    /**
     * Styles a Card surface: gradient or background (theme {@code surface} when none), corner
     * radii, border, elevation (dp, drawn as the native shadow) and padding. Sides without padding
     * use the theme {@code padding().xs()} value, applied as px without dp conversion.
     *
     * @param surface FrameLayout of the card
     * @param props   card props to apply
     * @param theme   theme that provides the fallbacks
     */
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
            // GradientDrawable wants 8 values, an (x, y) radius pair per corner, in the order top-left,
            // top-right, bottom-right, bottom-left; each corner here is circular, so x == y.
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

    /**
     * Styles a Canva surface: background (theme {@code background} when none), corner radius
     * (theme {@code radiusMd} when none), padding and a border only when a width or a dashed
     * style is set; unlike Card, a border color alone does not enable it.
     *
     * @param surface canvas view
     * @param props   canvas props to apply
     * @param theme   theme that provides the fallbacks
     */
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

    /**
     * Styles a FlowRow: background (theme {@code background} when none, so unlike Column/Row it is
     * never transparent), padding and click action. LayoutParams are only created when the view
     * has none yet: fill or fixed width, and the height prop as a dimension.
     *
     * @param surface flow layout
     * @param props   flow props to apply
     * @param theme   theme that provides the fallbacks
     */
    private void styleFlowRow(View surface, FlowRowProps props, ThemeInterface theme) {
        surface.setBackgroundColor(color(props.getBgColor() == null
            ? theme.colors().background() : props.getBgColor()));
        applyLayoutPadding(surface, props);
        if (props.getOnClick() != null) surface.setOnClickListener(ignored -> { Haptics.tap(); props.getOnClick().run(); });
        ViewGroup.LayoutParams params = surface.getLayoutParams();
        if (params == null) params = new ViewGroup.LayoutParams(
            props.hasFillWidth() ? -1 : dimension(props.getWidth()), dimension(props.getHeight()));
        surface.setLayoutParams(params);
    }

    /**
     * Creates a SimpleTable as a {@code BoundedTableScroll} (vertical, bounded size) containing a
     * HorizontalScrollView with a vertical LinearLayout of rows (header first). When the table has
     * a data state, every change rebuilds the rows on the main thread.
     *
     * @param table   table component with columns, data and props
     * @param cleanup list that receives the data subscription
     * @return the outer scroll view
     */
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

    /**
     * Rebuilds all rows of a table: a 1dp divider in the separator color (theme {@code border} when
     * none) between rows, then the header and one row per visible item.
     *
     * @param table table component
     * @param rows  vertical layout that holds the rows
     * @param theme theme that provides the fallback colors
     */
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

    /**
     * Creates one table row. Background: header color, selection color when the item is the
     * selected one (by identity), or the even/odd colors when the table is striped. Each cell has
     * the column width in dp (140dp when not set) and 12/8dp padding; header cells are bold.
     * Item rows get a ripple in the hover color; a click selects the item, dispatches the
     * selection and rebuilds the rows, and a second click within 350 ms also dispatches a double
     * click. A row focused by keyboard or D-pad shows the focus color; losing focus rebuilds the rows.
     *
     * @param table  table component
     * @param item   row item, or {@code null} for the header
     * @param index  item position, used for striping; -1 for the header
     * @param header {@code true} for the header row
     * @param theme  theme that provides the fallback colors
     * @return the row view
     */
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
            // One-element array so the click lambda can update the timestamp of the previous click.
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

    /**
     * Extracts a cell value with the column's extractor. Any runtime error from the extractor
     * (including a ClassCastException from the unchecked cast) yields an empty cell instead of
     * aborting the rendering of the whole table.
     *
     * @param column column that owns the extractor
     * @param item   row item
     * @return the cell value, possibly {@code null}, or an empty string on error
     */
    private Object tableValue(SimpleTable.Column<?> column, Object item) {
        try { return ((java.util.function.Function<Object, Object>) column.valueExtractor()).apply(item); }
        catch (RuntimeException error) { return ""; }
    }

    /**
     * Forwards a row selection to the table's listeners. The cast is safe because the item comes
     * from the table's own {@code visibleItems()}.
     *
     * @param table table whose listeners are notified
     * @param item  selected item
     */
    @SuppressWarnings("unchecked")
    private void dispatchTableSelect(SimpleTable<?> table, Object item) {
        ((SimpleTable<Object>) table).dispatchSelect(item);
    }

    /**
     * Forwards a row double click to the table's listeners. The cast is safe because the item comes
     * from the table's own {@code visibleItems()}.
     *
     * @param table table whose listeners are notified
     * @param item  double-clicked item
     */
    @SuppressWarnings("unchecked")
    private void dispatchTableDoubleClick(SimpleTable<?> table, Object item) {
        ((SimpleTable<Object>) table).dispatchDoubleClick(item);
    }

    /**
     * Paints the table frame: background (theme {@code background} when none), corner radius
     * (theme {@code radiusMd} when none) and a border only when a width or a dashed style is set.
     *
     * @param table outer view of the table
     * @param props table props to apply
     * @param theme theme that provides the fallbacks
     */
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

    /**
     * @param value    optional prop value
     * @param fallback value used when {@code value} is {@code null}
     * @return {@code value}, or {@code fallback} when it is {@code null}
     */
    private String valueOr(String value, String fallback) { return value == null ? fallback : value; }

    /**
     * Applies InputProps to an input. On the EditText: font size, text color (props or tone),
     * placeholder color, font family and weight, maximum width, minimum and maximum height (dp) and
     * padding. With a Material wrapper ({@code layout} not {@code null}): label color from the tone,
     * box stroke color (props or theme {@code primary}), optional box background, stroke width
     * (focused and unfocused alike) and corner radius. Without a wrapper (variant {@code PLAIN}) a
     * GradientDrawable background is built when any background or border prop is set, with theme
     * fallbacks. Dashed borders are only supported in the plain variant.
     *
     * @param field  native text field
     * @param layout Material wrapper, or {@code null} for the plain variant
     * @param props  input props to apply
     * @param theme  theme that provides the fallbacks
     */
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
        if (field.getParent() instanceof PasswordBox box) box.style(theme);
    }

    /**
     * Paints the background of a Column or Row. Precedence for ContainerProps: background image
     * (a classpath resource read relative to the props class, decoded once and kept across theme
     * changes), gradient, theme {@code background}, theme {@code surface}. Then, for any layout: the
     * explicit {@code bgColor}, or no background at all.
     *
     * @param view   native layout
     * @param layout component whose props are applied
     * @param theme  theme that provides the token colors
     * @throws IllegalStateException when the image resource exists but cannot be read; a missing
     *                               or undecodable resource falls through to the other options
     */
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

    /**
     * Maps the Input's keyboard action to the IME constant. {@code DEFAULT} means Done for
     * single-line fields and "no Enter action" for multiline fields, where Enter inserts a new line.
     *
     * @param input input component
     * @return an {@code EditorInfo} IME action or flag
     */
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

    /**
     * Runs the native default of a keyboard action, when the runtime asks for it: Next and Previous
     * move the focus to the neighbouring focusable view, Done hides the soft keyboard. Go, Search
     * and Send have no native default; the application handles them.
     *
     * @param field  field where the action happened
     * @param action IME action constant
     */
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

    /**
     * Styles a native Button from ButtonProps resolved against the theme: gradient or background
     * color, corner radius, border (at least 1px when dashed), text color, size, family and weight.
     * The background is a RippleDrawable in the text color at alpha {@code 0x33} (20%). The native
     * all-caps, elevation animator and minimum sizes are removed so the padding alone decides the
     * size, as on the desktop. The horizontal padding is remembered for {@link #centerButtonIcon},
     * and the {@code DISABLED} variant disables the button.
     *
     * @param b     native button
     * @param p     button props
     * @param theme theme that resolves the props
     */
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

    /**
     * Places the Input icon before the text, 12dp away, tinted by the theme unless it has its own tint.
     *
     * @param field native text field
     * @param input Input component with the optional icon; nothing happens without one
     * @param theme theme whose {@code textSecondary} color is the default tint
     */
    private void styleInputIcon(EditText field, Input input, ThemeInterface theme) {
        ResourceIcon icon = input.icon();
        if (icon == null) return;
        Drawable drawable = resolveDrawable(icon.resource());
        drawable.setBounds(0, 0, dp(icon.size()), dp(icon.size()));
        drawable.setTint(color(icon.tint() == null ? theme.colors().textSecondary() : icon.tint()));
        field.setCompoundDrawablesRelative(drawable, null, null, null);
        field.setCompoundDrawablePadding(dp(12));
    }

    /**
     * Shows the button's ResourceIcon at the start, or at the end with {@code iconOnRight}, sized
     * in dp, tinted with its own tint or the current text color, 8dp away from the text. A layout
     * listener is added once per button to keep icon and text centered together; without an icon
     * the compound drawables are cleared.
     *
     * @param view   native button
     * @param button Button component with the icon
     */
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

    /**
     * Smallest horizontal padding (px) requested by each button's props; {@link #centerButtonIcon}
     * never goes below it. Weak keys, so entries disappear with the views.
     */
    private final Map<View, Integer> buttonSidePadding = new WeakHashMap<>();
    /** Buttons that already have the centering layout listener, so restyles do not add it twice. */
    private final Set<View> iconCenteredButtons = Collections.newSetFromMap(new WeakHashMap<>());

    /**
     * O Button nativo põe o drawable na borda; num botão largo (fillWidth) o
     * ícone ficaria longe do texto. Ajusta o padding lateral para manter texto
     * e ícone juntos e centralizados, como no JavaFX.
     * <p>Example: a 300px button with 100px of text, a 36px icon and a 16px gap has 152px of
     * content, so each side gets (300 - 152) / 2 = 74px, never less than the props padding.
     * The padding change is posted because it cannot be applied during the layout pass.</p>
     *
     * @param v  button whose layout changed
     * @param l  new left edge (unused; listener signature)
     * @param t  new top edge (unused)
     * @param r  new right edge (unused)
     * @param b  new bottom edge (unused)
     * @param ol old left edge (unused)
     * @param ot old top edge (unused)
     * @param or old right edge (unused)
     * @param ob old bottom edge (unused)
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
     * @param source image source path or resource name; blank clears the image
     * @throws IllegalArgumentException when no file, asset or drawable matches the source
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

    /**
     * Loads the drawable of a ResourceIcon: {@code android:drawable/name} from the platform
     * resources, {@code drawable/name} or a bare {@code name} from the app package. Returns a
     * {@code mutate()}d copy, so tinting one icon does not tint other users of the same resource.
     *
     * @param resource resource reference
     * @return a drawable that can be tinted independently
     * @throws IllegalArgumentException when the resource does not exist
     */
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
