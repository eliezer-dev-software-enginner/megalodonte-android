package megalodonte.components;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import megalodonte.base.components.Component;
import megalodonte.base.state.ReadableState;
import megalodonte.props.SimpleTableProps;

/**
 * A typed native table with declarative columns and reactive rows.
 * <p>
 * Rows are rebuilt whenever the data state notifies; the table shows
 * {@link #visibleItems()} (the current page when paginated). Each tap on a row
 * selects it and calls the selection callback; a second tap on the same row
 * within 350 ms also calls the double-click callback. Callbacks run on the UI
 * thread.
 * </p>
 *
 * @param <T> row item type
 */
public final class SimpleTable<T> extends Component {
    /**
     * Column definition.
     *
     * @param title          header text
     * @param valueExtractor returns the cell value for a row item; shown with
     *                       {@code toString()}, and as an empty cell when it
     *                       returns {@code null} or throws
     * @param width          width in dp, or {@code null} for the default 140 dp
     * @param <T>            row item type
     */
    public record Column<T>(String title, Function<T, Object> valueExtractor, Double width) { }
    private final SimpleTableProps props;
    private final List<Column<T>> columns = new ArrayList<>();
    private ReadableState<List<T>> data;
    private Consumer<T> onItemSelectChange = ignored -> { };
    private Consumer<T> onItemDoubleClick = ignored -> { };
    // Sentinel: any value <= 0 (-1 by default) means "no pagination", so every item is visible.
    private int pageSize = -1;
    private int currentPage;

    /** Creates an empty table with default styling. */
    public SimpleTable() { this(new SimpleTableProps()); }
    /**
     * Creates an empty table.
     *
     * @param props colors, size limits and other styling
     */
    public SimpleTable(SimpleTableProps props) { this.props = Objects.requireNonNull(props); }
    /**
     * Binds the rows to a list state. Without it the table has no rows.
     *
     * @param state row items; every notification repopulates the mounted table
     * @return this table, for chaining
     */
    public SimpleTable<T> fromData(ReadableState<List<T>> state) { data = Objects.requireNonNull(state); return this; }
    /**
     * Shows the rows in pages and returns to the first page.
     *
     * @param size rows per page
     * @return this table, for chaining
     * @throws IllegalArgumentException when {@code size} is not positive
     */
    public SimpleTable<T> paginate(int size) {
        if (size <= 0) throw new IllegalArgumentException("Page size must be positive");
        pageSize = size; currentPage = 0; return this;
    }
    /**
     * Advances to the next page; does nothing on the last page. Only the page
     * index changes: the mounted rows are repopulated on the next data
     * notification or row tap, not by this call.
     */
    public void nextPage() {
        int pages = totalPages(); if (currentPage + 1 < pages) currentPage++;
    }
    /**
     * Goes back one page; does nothing on the first page. Like
     * {@link #nextPage()}, it does not repopulate the mounted rows by itself.
     */
    public void previousPage() { if (currentPage > 0) currentPage--; }
    /**
     * Sets the callback for row taps, replacing the previous one.
     *
     * @param callback receives the tapped row item
     * @return this table, for chaining
     */
    public SimpleTable<T> onItemSelectChange(Consumer<T> callback) {
        onItemSelectChange = Objects.requireNonNull(callback); return this;
    }
    /**
     * Sets the callback for double taps (two taps on a row within 350 ms),
     * replacing the previous one. The selection callback runs as well.
     *
     * @param callback receives the double-tapped row item
     * @return this table, for chaining
     */
    public SimpleTable<T> onItemDoubleClick(Consumer<T> callback) {
        onItemDoubleClick = Objects.requireNonNull(callback); return this;
    }
    /**
     * Starts the column declaration, matching the desktop fluent API:
     * {@code table.header().columns().column("Name", Person::name).build()}.
     *
     * @return a builder bound to this table
     */
    public HeaderBuilder header() { return new HeaderBuilder(); }
    /** Step of the fluent column declaration; see {@link #header()}. */
    public final class HeaderBuilder {
        /**
         * Moves to the column list.
         *
         * @return a builder that appends columns to this table
         */
        public ColumnsBuilder columns() { return new ColumnsBuilder(); }
        /**
         * Ends the declaration.
         *
         * @return the owning table
         */
        public SimpleTable<T> build() { return SimpleTable.this; }
    }
    /** Appends columns to the owning table, in display order. */
    public final class ColumnsBuilder {
        /**
         * Appends a column with the default width (140 dp).
         *
         * @param title     header text
         * @param extractor returns the cell value for a row item
         * @return this builder, for chaining
         */
        public ColumnsBuilder column(String title, Function<T, Object> extractor) {
            return column(title, extractor, null);
        }
        /**
         * Appends a column.
         *
         * @param title     header text
         * @param extractor returns the cell value for a row item
         * @param width     width in dp, or {@code null} for the default 140 dp
         * @return this builder, for chaining
         */
        public ColumnsBuilder column(String title, Function<T, Object> extractor, Double width) {
            columns.add(new Column<>(Objects.requireNonNull(title), Objects.requireNonNull(extractor), width));
            return this;
        }
        /**
         * Ends the declaration.
         *
         * @return the owning table
         */
        public SimpleTable<T> build() { return SimpleTable.this; }
    }
    /**
     * Returns the styling options.
     *
     * @return the props given to the constructor
     */
    public SimpleTableProps props() { return props; }
    /**
     * Returns the declared columns.
     *
     * @return an immutable copy, in display order
     */
    public List<Column<T>> columns() { return List.copyOf(columns); }
    /**
     * Returns the row state.
     *
     * @return the state given to {@link #fromData}, or {@code null} when unset
     */
    public ReadableState<List<T>> data() { return data; }
    /**
     * Returns the rows to display: all items, or the current page when
     * paginated. Example: 25 items, page size 10, third page (index 2) gives
     * items 20 to 24. If the list shrank below the current page, the result
     * is empty until the page is moved back.
     *
     * @return an immutable copy of the visible items; empty without data
     */
    public List<T> visibleItems() {
        List<T> all = data == null || data.get() == null ? List.of() : data.get();
        if (pageSize <= 0) return List.copyOf(all);
        int from = Math.min(currentPage * pageSize, all.size());
        return List.copyOf(all.subList(from, Math.min(from + pageSize, all.size())));
    }
    /**
     * Counts the pages, rounding up: 25 items with page size 10 give 3 pages.
     * Without pagination the count is 0 for no items and 1 otherwise; with
     * pagination it is at least 1 even when there are no items.
     *
     * @return the number of pages
     */
    public int totalPages() {
        int count = data == null || data.get() == null ? 0 : data.get().size();
        return pageSize <= 0 ? (count == 0 ? 0 : 1) : Math.max(1, (count + pageSize - 1) / pageSize);
    }
    /**
     * Renderer entry point for a row tap; client code uses
     * {@link #onItemSelectChange(Consumer)}.
     *
     * @param item tapped row item
     */
    public void dispatchSelect(T item) { onItemSelectChange.accept(item); }
    /**
     * Renderer entry point for a double tap; client code uses
     * {@link #onItemDoubleClick(Consumer)}.
     *
     * @param item double-tapped row item
     */
    public void dispatchDoubleClick(T item) { onItemDoubleClick.accept(item); }
}
