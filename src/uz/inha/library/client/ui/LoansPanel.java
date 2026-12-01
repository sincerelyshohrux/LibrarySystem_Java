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

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/** "Berish / Qaytarish" sahifasi. */
public class LoansPanel extends JPanel {

    private final ServerConnection conn;
    private final ListTableModel<Loan> model = new ListTableModel<>(List.of(
            new Column<>("ID", Integer.class, Loan::getId),
            new Column<>("Kitob", String.class, Loan::getBookTitle),
            new Column<>("A'zo", String.class, Loan::getMemberName),
            new Column<>("Berilgan", LocalDate.class, Loan::getLoanDate),
            new Column<>("Muddat", LocalDate.class, Loan::getDueDate),
            new Column<>("Qaytarilgan", String.class, l -> Objects.toString(l.getReturnDate(), "—")),
            new Column<>("Holat", Loan.class, l -> l)));
    private final JTable table = UiUtil.createTable(model);
    private final JCheckBox onlyActive = new JCheckBox("Faqat qaytarilmaganlar", true);
    private List<Loan> all = List.of();

    public LoansPanel(ServerConnection conn) {
        super(new BorderLayout(0, 14));
        this.conn = conn;
        setOpaque(false);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(1).setCellRenderer(Avatars.renderer(false));
        table.getColumnModel().getColumn(2).setCellRenderer(Avatars.renderer(true));
        table.getColumnModel().getColumn(1).setPreferredWidth(230);
        table.getColumnModel().getColumn(2).setPreferredWidth(190);
        table.getColumnModel().getColumn(6).setPreferredWidth(150);
        table.setDefaultRenderer(Loan.class, new StatusRenderer());

        JButton issue = Theme.primary("+  Kitob berish");
        JButton ret = Theme.secondary("✓  Qaytarib olish");
        issue.addActionListener(e -> issueBook(null));
        ret.addActionListener(e -> returnBook());
        onlyActive.setOpaque(false);
        onlyActive.addActionListener(e -> applyFilter());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(ret);
        right.add(issue);
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(onlyActive, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);

        add(toolbar, BorderLayout.NORTH);
        add(UiUtil.tableCard(table), BorderLayout.CENTER);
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

    /** Holat: yashil "Berilgan", qizil "Muddati o'tgan", kulrang "Qaytarilgan". */
    private static class StatusRenderer implements TableCellRenderer {
        private final Theme.Badge badge = new Theme.Badge();

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel,
                                                       boolean focus, int row, int col) {
            Loan l = (Loan) value;
            Color bg = sel ? t.getSelectionBackground() : t.getBackground();
            Color c = l.isReturned() ? Theme.MUTED : l.isOverdue() ? Theme.DANGER : Theme.SUCCESS;
            badge.set(l.getStatus(), c, bg);
            return badge;
        }
    }
}
