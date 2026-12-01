package uz.inha.library.client.ui;

import com.formdev.flatlaf.icons.FlatSearchIcon;

import javax.swing.BorderFactory;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.TableModel;
import java.awt.Font;

/** Umumiy kichik yordamchi metodlar. */
public final class UiUtil {

    private UiUtil() { }

    public static JTable createTable(TableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(38);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
        table.getTableHeader().setReorderingAllowed(false);
        // raqamli ustunlar (ID, yil) markazda
        ((javax.swing.table.DefaultTableCellRenderer) table.getDefaultRenderer(Integer.class))
                .setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        return table;
    }

    /** Jadvalni oq karta ichiga joylaydi. */
    public static Theme.Card tableCard(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        Theme.Card card = new Theme.Card(scroll);
        card.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        return card;
    }

    public static JTextField searchField(String placeholder) {
        JTextField f = new JTextField(24);
        f.putClientProperty("JTextField.placeholderText", placeholder);
        f.putClientProperty("JTextField.leadingIcon", new FlatSearchIcon());
        f.putClientProperty("JTextField.showClearButton", true);
        f.putClientProperty("FlatLaf.style", "margin:6,8,6,8");
        return f;
    }

    /** Tanlangan qatorning model indeksini qaytaradi (saralash bo'lsa ham to'g'ri). -1 = tanlanmagan. */
    public static int selectedModelRow(JTable table) {
        int viewRow = table.getSelectedRow();
        return viewRow < 0 ? -1 : table.convertRowIndexToModel(viewRow);
    }
}
