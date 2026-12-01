package uz.inha.library.client.ui.table;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Har qanday obyektlar ro'yxatini JTable'da ko'rsatish uchun umumiy model.
 * Ustunlar: nom + qiymatni olish funksiyasi.
 */
public class ListTableModel<T> extends AbstractTableModel {

    public record Column<T>(String name, Class<?> type, Function<T, Object> getter) { }

    private final List<Column<T>> columns;
    private List<T> items = new ArrayList<>();

    public ListTableModel(List<Column<T>> columns) {
        this.columns = columns;
    }

    public void setItems(List<T> items) {
        this.items = new ArrayList<>(items);
        fireTableDataChanged();
    }

    public T getItem(int row) {
        return items.get(row);
    }

    @Override public int getRowCount() { return items.size(); }
    @Override public int getColumnCount() { return columns.size(); }
    @Override public String getColumnName(int col) { return columns.get(col).name(); }
    @Override public Class<?> getColumnClass(int col) { return columns.get(col).type(); }

    @Override
    public Object getValueAt(int row, int col) {
        return columns.get(col).getter().apply(items.get(row));
    }
}
