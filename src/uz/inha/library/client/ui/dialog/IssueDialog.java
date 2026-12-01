package uz.inha.library.client.ui.dialog;

import uz.inha.library.common.model.Book;
import uz.inha.library.common.model.Member;
import uz.inha.library.common.net.IssueData;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.Component;
import java.awt.Window;
import java.util.List;

/** Kitob berish oynasi: kitob + a'zo + necha kunga. */
public class IssueDialog extends FormDialog {

    private final JComboBox<Book> book;
    private final JComboBox<Member> member;
    private final JSpinner days = new JSpinner(new SpinnerNumberModel(14, 1, 90, 1));

    private IssueDialog(Window owner, List<Book> books, List<Member> members, Book preselected) {
        super(owner, "Kitob berish");
        book = new JComboBox<>(books.toArray(new Book[0]));
        member = new JComboBox<>(members.toArray(new Member[0]));
        book.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean sel, boolean focus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, sel, focus);
                if (value instanceof Book b) {
                    l.setText(b.getTitle() + " — " + b.getAuthor() + "  (bo'sh: " + b.getAvailableCopies() + ")");
                }
                return l;
            }
        });
        if (preselected != null) {
            for (Book b : books) {
                if (b.getId() == preselected.getId()) book.setSelectedItem(b);
            }
        }
        addField("Kitob", book);
        addField("A'zo", member);
        addField("Muddat (kun)", days);
    }

    @Override
    protected String validateForm() {
        if (book.getSelectedItem() == null) return "Bo'sh nusxasi bor kitob yo'q";
        if (member.getSelectedItem() == null) return "A'zo tanlang";
        return null;
    }

    public static IssueData show(Window owner, List<Book> books, List<Member> members, Book preselected) {
        IssueDialog d = new IssueDialog(owner, books, members, preselected);
        d.showDialog();
        if (!d.saved) return null;
        return new IssueData(((Book) d.book.getSelectedItem()).getId(),
                ((Member) d.member.getSelectedItem()).getId(), (Integer) d.days.getValue());
    }
}
