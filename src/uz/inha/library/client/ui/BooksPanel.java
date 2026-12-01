package uz.inha.library.client.ui;

import uz.inha.library.client.net.ServerConnection;
import uz.inha.library.client.ui.dialog.BookDialog;
import uz.inha.library.client.ui.table.ListTableModel;
import uz.inha.library.client.ui.table.ListTableModel.Column;
import uz.inha.library.common.model.Book;
import uz.inha.library.common.model.User;
import uz.inha.library.common.net.RequestType;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/** "Kitoblar" sahifasi: qidiruv, jadval, qo'shish/tahrirlash/o'chirish. */
public class BooksPanel extends JPanel {

    private final ServerConnection conn;
    private final ListTableModel<Book> model = new ListTableModel<>(List.of(
            new Column<>("ID", Integer.class, Book::getId),
            new Column<>("Nomi", String.class, Book::getTitle),
            new Column<>("Muallif", String.class, Book::getAuthor),
            new Column<>("Janr", String.class, Book::getGenre),
            new Column<>("Yili", Integer.class, Book::getYear),
            new Column<>("Nusxalar", String.class, b -> b.getAvailableCopies() + " / " + b.getTotalCopies()),
            new Column<>("Holat", Book.class, b -> b)));
    private final JTable table = UiUtil.createTable(model);
    private final JTextField search = UiUtil.searchField("Nomi, muallif, janr yoki ISBN bo'yicha qidirish...");
    private final JLabel count = Theme.muted("");
    private Runnable onIssueRequested = () -> { };

    public BooksPanel(ServerConnection conn, User user) {
        super(new BorderLayout(0, 14));
        this.conn = conn;
        setOpaque(false);

        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(1).setCellRenderer(Avatars.renderer(false));
        table.getColumnModel().getColumn(1).setPreferredWidth(260);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        table.setDefaultRenderer(Book.class, new StatusRenderer());

        Timer debounce = new Timer(300, e -> reload());
        debounce.setRepeats(false);
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { debounce.restart(); }
            public void removeUpdate(DocumentEvent e) { debounce.restart(); }
            public void changedUpdate(DocumentEvent e) { debounce.restart(); }
        });

        JButton add = Theme.primary("+  Yangi kitob");
        JButton edit = Theme.secondary("Tahrirlash");
        JButton delete = Theme.danger("O'chirish");
        JButton issue = Theme.secondary("Kitobni berish  →");
        delete.setEnabled(user.isAdmin());
        delete.setToolTipText(user.isAdmin() ? "Tanlangan kitobni o'chirish" : "Faqat ADMIN o'chira oladi");

        add.addActionListener(e -> addBook());
        edit.addActionListener(e -> editBook());
        delete.addActionListener(e -> deleteBook());
        issue.addActionListener(e -> onIssueRequested.run());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) editBook();
            }
        });

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        left.add(search);
        left.add(count);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(issue);
        right.add(edit);
        right.add(delete);
        right.add(add);
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);

        add(toolbar, BorderLayout.NORTH);
        add(UiUtil.tableCard(table), BorderLayout.CENTER);
    }

    public void setOnIssueRequested(Runnable r) { this.onIssueRequested = r; }

    public Book getSelectedBook() {
        int row = UiUtil.selectedModelRow(table);
        return row < 0 ? null : model.getItem(row);
    }

    public void reload() {
        String text = search.getText().trim();
        Async.run(this,
                () -> text.isEmpty()
                        ? conn.<List<Book>>call(RequestType.GET_BOOKS)
                        : conn.<List<Book>>call(RequestType.SEARCH_BOOKS, text),
                books -> {
                    if (!text.equals(search.getText().trim())) {
                        return; // foydalanuvchi bu orada boshqa narsa yozdi
                    }
                    model.setItems(books);
                    count.setText(books.size() + " ta kitob");
                });
    }

    private void addBook() {
        Book b = BookDialog.show(SwingUtilities.getWindowAncestor(this), null);
        if (b != null) {
            Async.run(this, () -> conn.call(RequestType.ADD_BOOK, b), r -> { });
        }
    }

    private void editBook() {
        Book selected = getSelectedBook();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Avval jadvaldan kitob tanlang");
            return;
        }
        Book b = BookDialog.show(SwingUtilities.getWindowAncestor(this), selected);
        if (b != null) {
            Async.run(this, () -> conn.call(RequestType.UPDATE_BOOK, b), r -> { });
        }
    }

    private void deleteBook() {
        Book selected = getSelectedBook();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Avval jadvaldan kitob tanlang");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "\"" + selected.getTitle() + "\" o'chirilsinmi?", "Tasdiqlang",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            Async.run(this, () -> conn.call(RequestType.DELETE_BOOK, selected.getId()), r -> { });
        }
    }

    /** Bo'sh nusxa bo'lsa yashil "Mavjud", bo'lmasa qizil "Tugagan". */
    private static class StatusRenderer implements TableCellRenderer {
        private final Theme.Badge badge = new Theme.Badge();

        @Override
        public java.awt.Component getTableCellRendererComponent(JTable t, Object value, boolean sel,
                                                                boolean focus, int row, int col) {
            Book b = (Book) value;
            java.awt.Color bg = sel ? t.getSelectionBackground() : t.getBackground();
            if (b.isAvailable()) badge.set("Mavjud", Theme.SUCCESS, bg);
            else badge.set("Tugagan", Theme.DANGER, bg);
            return badge;
        }
    }
}
