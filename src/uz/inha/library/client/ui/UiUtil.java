package uz.inha.library.client.ui;

import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import java.awt.Font;

/** Umumiy kichik yordamchi metodlar. */
public final class UiUtil {

    private UiUtil() { }

    public static JTable createTable(javax.swing.table.TableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
        table.setShowHorizontalLines(true);
        return table;
    }

    /** Tanlangan qatorning model indeksini qaytaradi (saralash bo'lsa ham to'g'ri). -1 = tanlanmagan. */
    public static int selectedModelRow(JTable table) {
        int viewRow = table.getSelectedRow();
        return viewRow < 0 ? -1 : table.convertRowIndexToModel(viewRow);
    }

    public static JButton button(String text, String tooltip) {
        JButton b = new JButton(text);
        b.setToolTipText(tooltip);
        return b;
    }
}
