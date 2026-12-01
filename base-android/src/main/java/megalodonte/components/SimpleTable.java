package megalodonte.components;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import megalodonte.base.components.Component;
import megalodonte.base.state.ReadableState;
import megalodonte.props.SimpleTableProps;

/** A typed native table with declarative columns and reactive rows. */
public final class SimpleTable<T> extends Component {
    public record Column<T>(String title, Function<T, Object> valueExtractor, Double width) { }
    private final SimpleTableProps props;
    private final List<Column<T>> columns = new ArrayList<>();
    private ReadableState<List<T>> data;
    private Consumer<T> onItemSelectChange = ignored -> { };
    private Consumer<T> onItemDoubleClick = ignored -> { };
    private int pageSize = -1;
    private int currentPage;

    public SimpleTable() { this(new SimpleTableProps()); }
    public SimpleTable(SimpleTableProps props) { this.props = Objects.requireNonNull(props); }
    public SimpleTable<T> fromData(ReadableState<List<T>> state) { data = Objects.requireNonNull(state); return this; }
    public SimpleTable<T> paginate(int size) {
        if (size <= 0) throw new IllegalArgumentException("Page size must be positive");
        pageSize = size; currentPage = 0; return this;
    }
    public void nextPage() {
        int pages = totalPages(); if (currentPage + 1 < pages) currentPage++;
    }
    public void previousPage() { if (currentPage > 0) currentPage--; }
    public SimpleTable<T> onItemSelectChange(Consumer<T> callback) {
        onItemSelectChange = Objects.requireNonNull(callback); return this;
    }
    public SimpleTable<T> onItemDoubleClick(Consumer<T> callback) {
        onItemDoubleClick = Objects.requireNonNull(callback); return this;
    }
    public HeaderBuilder header() { return new HeaderBuilder(); }
    public final class HeaderBuilder {
        public ColumnsBuilder columns() { return new ColumnsBuilder(); }
        public SimpleTable<T> build() { return SimpleTable.this; }
    }
    public final class ColumnsBuilder {
        public ColumnsBuilder column(String title, Function<T, Object> extractor) {
            return column(title, extractor, null);
        }
        public ColumnsBuilder column(String title, Function<T, Object> extractor, Double width) {
            columns.add(new Column<>(Objects.requireNonNull(title), Objects.requireNonNull(extractor), width));
            return this;
        }
        public SimpleTable<T> build() { return SimpleTable.this; }
    }
    public SimpleTableProps props() { return props; }
    public List<Column<T>> columns() { return List.copyOf(columns); }
    public ReadableState<List<T>> data() { return data; }
    public List<T> visibleItems() {
        List<T> all = data == null || data.get() == null ? List.of() : data.get();
        if (pageSize <= 0) return List.copyOf(all);
        int from = Math.min(currentPage * pageSize, all.size());
        return List.copyOf(all.subList(from, Math.min(from + pageSize, all.size())));
    }
    public int totalPages() {
        int count = data == null || data.get() == null ? 0 : data.get().size();
        return pageSize <= 0 ? (count == 0 ? 0 : 1) : Math.max(1, (count + pageSize - 1) / pageSize);
    }
    public void dispatchSelect(T item) { onItemSelectChange.accept(item); }
    public void dispatchDoubleClick(T item) { onItemDoubleClick.accept(item); }
}
