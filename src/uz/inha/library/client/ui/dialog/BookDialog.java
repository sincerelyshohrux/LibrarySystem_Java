package uz.inha.library.client.ui.dialog;

import uz.inha.library.common.model.Book;

import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.Window;
import java.time.LocalDate;

/** Kitob qo'shish / tahrirlash oynasi. */
public class BookDialog extends FormDialog {

    private final JTextField title = new JTextField(24);
    private final JTextField author = new JTextField(24);
    private final JTextField isbn = new JTextField(24);
    private final JTextField genre = new JTextField(24);
    private final JSpinner year = new JSpinner(
            new SpinnerNumberModel(LocalDate.now().getYear(), 0, LocalDate.now().getYear() + 1, 1));
    private final JSpinner copies = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));

    private final Book original;

    private BookDialog(Window owner, Book book) {
        super(owner, book == null ? "Yangi kitob" : "Kitobni tahrirlash");
        this.original = book;
        year.setEditor(new JSpinner.NumberEditor(year, "#"));

        addField("Nomi *", title);
        addField("Muallif *", author);
        addField("ISBN", isbn);
        addField("Janr", genre);
        addField("Yili", year);
        addField("Nusxalar soni", copies);

        if (book != null) {
            title.setText(book.getTitle());
            author.setText(book.getAuthor());
            isbn.setText(book.getIsbn());
            genre.setText(book.getGenre());
            year.setValue(book.getYear());
            copies.setValue(book.getTotalCopies());
        }
    }

    @Override
    protected String validateForm() {
        if (title.getText().isBlank()) return "Kitob nomini kiriting";
        if (author.getText().isBlank()) return "Muallifni kiriting";
        return null;
    }

    /** Oynani ko'rsatadi; "Saqlash" bosilsa Book, aks holda null qaytaradi. */
    public static Book show(Window owner, Book book) {
        BookDialog d = new BookDialog(owner, book);
        d.showDialog();
        if (!d.saved) return null;
        return new Book.Builder()
                .id(book == null ? 0 : book.getId())
                .title(d.title.getText().trim())
                .author(d.author.getText().trim())
                .isbn(d.isbn.getText().trim())
                .genre(d.genre.getText().trim())
                .year((Integer) d.year.getValue())
                .copies((Integer) d.copies.getValue())
                .build();
    }
}
