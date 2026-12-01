package uz.inha.library.client.ui.dialog;

import uz.inha.library.common.model.Member;

import javax.swing.JTextField;
import java.awt.Window;

/** A'zo qo'shish / tahrirlash oynasi. */
public class MemberDialog extends FormDialog {

    private final JTextField name = new JTextField(24);
    private final JTextField email = new JTextField(24);
    private final JTextField phone = new JTextField(24);

    private MemberDialog(Window owner, Member m) {
        super(owner, m == null ? "Yangi a'zo" : "A'zoni tahrirlash");
        addField("Ism-familiya *", name);
        addField("Email", email);
        addField("Telefon", phone);
        if (m != null) {
            name.setText(m.getFullName());
            email.setText(m.getEmail());
            phone.setText(m.getPhone());
        }
    }

    @Override
    protected String validateForm() {
        if (name.getText().isBlank()) return "Ism-familiyani kiriting";
        String e = email.getText().trim();
        if (!e.isEmpty() && !e.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) return "Email noto'g'ri formatda";
        return null;
    }

    public static Member show(Window owner, Member m) {
        MemberDialog d = new MemberDialog(owner, m);
        d.showDialog();
        if (!d.saved) return null;
        return new Member(m == null ? 0 : m.getId(), d.name.getText().trim(),
                d.email.getText().trim(), d.phone.getText().trim());
    }
}
