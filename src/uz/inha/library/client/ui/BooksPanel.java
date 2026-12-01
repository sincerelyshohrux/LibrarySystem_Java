package uz.inha.library.client.ui;

import uz.inha.library.client.net.ServerConnection;
import uz.inha.library.client.ui.dialog.BookDialog;
import uz.inha.library.client.ui.table.ListTableModel;
import uz.inha.library.client.ui.table.ListTableModel.Column;
import uz.inha.library.common.model.Book;
import uz.inha.library.common.model.User;
import uz.inha.library.common.net.RequestType;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/** "Kitoblar" bo'limi: jadval, qidiruv, qo'shish/tahrirlash/o'chirish. */
public class BooksPanel extends JPanel {

    private final ServerConnection conn;
    private final ListTableModel<Book> model = new ListTableModel<>(List.of(
            new Column<>("ID", Integer.class, Book::getId),
            new Column<>("Nomi", String.class, Book::getTitle),
            new Column<>("Muallif", String.class, Book::getAuthor),
            new Column<>("Janr", String.class, Book::getGenre),
            new Column<>("Yili", Integer.class, Book::getYear),
            new Column<>("ISBN", String.class, Book::getIsbn),
            new Column<>("Jami", Integer.class, Book::getTotalCopies),
            new Column<>("Bo'sh", Integer.class, Book::getAvailableCopies)));
    private final JTable table = UiUtil.createTable(model);
    private final JTextField search = new JTextField(22);
    private final JLabel count = new JLabel();
    private Runnable onIssueRequested = () -> { };

    public BooksPanel(ServerConnection conn, User user) {
        super(new BorderLayout(8, 8));
        this.conn = conn;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(240);
        table.getColumnModel().getColumn(2).setPreferredWidth(170);
        table.getColumnModel().getColumn(5).setPreferredWidth(150);

        // --- yuqori: qidiruv ---
        search.putClientProperty("JTextField.placeholderText", "Nomi, muallif, janr yoki ISBN...");
        search.putClientProperty("JTextField.showClearButton", true);
        Timer debounce = new Timer(300, e -> reload());
        debounce.setRepeats(false);
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { debounce.restart(); }
            public void removeUpdate(DocumentEvent e) { debounce.restart(); }
            public void changedUpdate(DocumentEvent e) { debounce.restart(); }
        });
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.add(new JLabel("Qidirish:"));
        top.add(search);
        top.add(count);

        // --- pastki: tugmalar ---
        JButton add = UiUtil.button("+ Qo'shish", "Yangi kitob qo'shish");
        JButton edit = UiUtil.button("Tahrirlash", "Tanlangan kitobni tahrirlash");
        JButton delete = UiUtil.button("O'chirish", "Faqat ADMIN");
        JButton issue = UiUtil.button("Kitobni berish →", "Tanlangan kitobni a'zoga berish");
        JButton refresh = UiUtil.button("Yangilash", "Serverdan qayta yuklash");
        delete.setEnabled(user.isAdmin());

        add.addActionListener(e -> addBook());
        edit.addActionListener(e -> editBook());
        delete.addActionListener(e -> deleteBook());
        issue.addActionListener(e -> onIssueRequested.run());
        refresh.addActionListener(e -> reload());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        buttons.add(issue);
        buttons.add(refresh);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) editBook();
            }
        });

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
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
                    count.setText("  Topildi: " + books.size());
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
}
