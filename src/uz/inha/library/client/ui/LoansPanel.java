package uz.inha.library.client.ui;

import uz.inha.library.client.net.ServerConnection;
import uz.inha.library.client.ui.dialog.IssueDialog;
import uz.inha.library.client.ui.table.ListTableModel;
import uz.inha.library.client.ui.table.ListTableModel.Column;
import uz.inha.library.common.model.Book;
import uz.inha.library.common.model.Loan;
import uz.inha.library.common.model.Member;
import uz.inha.library.common.net.IssueData;
import uz.inha.library.common.net.RequestType;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/** "Berish / Qaytarish" bo'limi. */
public class LoansPanel extends JPanel {

    private static final Color OVERDUE = new Color(220, 53, 69);
    private static final Color RETURNED = new Color(140, 140, 140);
    private static final Color ACTIVE = new Color(25, 135, 84);

    private final ServerConnection conn;
    private final ListTableModel<Loan> model = new ListTableModel<>(List.of(
            new Column<>("ID", Integer.class, Loan::getId),
            new Column<>("Kitob", String.class, Loan::getBookTitle),
            new Column<>("A'zo", String.class, Loan::getMemberName),
            new Column<>("Berilgan", LocalDate.class, Loan::getLoanDate),
            new Column<>("Muddat", LocalDate.class, Loan::getDueDate),
            new Column<>("Qaytarilgan", String.class, l -> Objects.toString(l.getReturnDate(), "—")),
            new Column<>("Holat", String.class, Loan::getStatus)));
    private final JTable table = UiUtil.createTable(model);
    private final JCheckBox onlyActive = new JCheckBox("Faqat qaytarilmaganlar", true);
    private List<Loan> all = List.of();

    public LoansPanel(ServerConnection conn) {
        super(new BorderLayout(8, 8));
        this.conn = conn;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(220);
        table.setDefaultRenderer(Object.class, new StatusRenderer());
        table.setDefaultRenderer(LocalDate.class, new StatusRenderer());

        JButton issue = UiUtil.button("+ Kitob berish", "Kitobni a'zoga berish");
        JButton ret = UiUtil.button("✓ Qaytarish", "Tanlangan kitobni qaytarib olish");
        JButton refresh = UiUtil.button("Yangilash", "Serverdan qayta yuklash");
        issue.addActionListener(e -> issueBook(null));
        ret.addActionListener(e -> returnBook());
        refresh.addActionListener(e -> reload());
        onlyActive.addActionListener(e -> applyFilter());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.add(onlyActive);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(issue);
        buttons.add(ret);
        buttons.add(refresh);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    public void reload() {
        Async.run(this, () -> conn.<List<Loan>>call(RequestType.GET_LOANS), loans -> {
            all = loans;
            applyFilter();
        });
    }

    private void applyFilter() {
        model.setItems(onlyActive.isSelected()
                ? all.stream().filter(l -> !l.isReturned()).toList()
                : all);
    }

    /** Kitob berish oynasini ochadi (preselected — oldindan tanlangan kitob, bo'lishi shart emas). */
    public void issueBook(Book preselected) {
        Async.run(this, () -> {
            List<Book> books = conn.<List<Book>>call(RequestType.GET_BOOKS);
            List<Member> members = conn.<List<Member>>call(RequestType.GET_MEMBERS);
            return new Object[]{books.stream().filter(Book::isAvailable).toList(), members};
        }, data -> {
            @SuppressWarnings("unchecked") List<Book> books = (List<Book>) data[0];
            @SuppressWarnings("unchecked") List<Member> members = (List<Member>) data[1];
            if (members.isEmpty()) {
                Async.showError(this, "Avval a'zo qo'shing");
                return;
            }
            IssueData d = IssueDialog.show(SwingUtilities.getWindowAncestor(this), books, members, preselected);
            if (d != null) {
                Async.run(this, () -> conn.<Loan>call(RequestType.ISSUE_BOOK, d), loan ->
                        JOptionPane.showMessageDialog(this, "\"" + loan.getBookTitle() + "\" "
                                + loan.getMemberName() + "ga berildi.\nQaytarish muddati: " + loan.getDueDate()));
            }
        });
    }

    private void returnBook() {
        int row = UiUtil.selectedModelRow(table);
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Avval jadvaldan yozuv tanlang");
            return;
        }
        Loan loan = model.getItem(row);
        if (loan.isReturned()) {
            JOptionPane.showMessageDialog(this, "Bu kitob allaqachon qaytarilgan");
            return;
        }
        Async.run(this, () -> conn.call(RequestType.RETURN_BOOK, loan.getId()), r -> { });
    }

    /** Muddati o'tganlar qizil, qaytarilganlar kulrang, faollari yashil "Holat". */
    private class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel,
                                                       boolean focus, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, value, sel, focus, row, col);
            if (!sel) {
                Loan l = model.getItem(t.convertRowIndexToModel(row));
                if (l.isOverdue()) c.setForeground(OVERDUE);
                else if (l.isReturned()) c.setForeground(RETURNED);
                else if (col == 6) c.setForeground(ACTIVE);
                else c.setForeground(t.getForeground());
            }
            return c;
        }
    }
}
