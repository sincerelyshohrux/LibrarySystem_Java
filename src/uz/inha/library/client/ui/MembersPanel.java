package uz.inha.library.client.ui;

import uz.inha.library.client.net.ServerConnection;
import uz.inha.library.client.ui.dialog.MemberDialog;
import uz.inha.library.client.ui.table.ListTableModel;
import uz.inha.library.client.ui.table.ListTableModel.Column;
import uz.inha.library.common.model.Member;
import uz.inha.library.common.model.User;
import uz.inha.library.common.net.RequestType;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/** "A'zolar" bo'limi. */
public class MembersPanel extends JPanel {

    private final ServerConnection conn;
    private final ListTableModel<Member> model = new ListTableModel<>(List.of(
            new Column<>("ID", Integer.class, Member::getId),
            new Column<>("Ism-familiya", String.class, Member::getFullName),
            new Column<>("Email", String.class, Member::getEmail),
            new Column<>("Telefon", String.class, Member::getPhone)));
    private final JTable table = UiUtil.createTable(model);

    public MembersPanel(ServerConnection conn, User user) {
        super(new BorderLayout(8, 8));
        this.conn = conn;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        table.getColumnModel().getColumn(0).setMaxWidth(60);

        JButton add = UiUtil.button("+ Qo'shish", "Yangi a'zo");
        JButton edit = UiUtil.button("Tahrirlash", "Tanlangan a'zoni tahrirlash");
        JButton delete = UiUtil.button("O'chirish", "Faqat ADMIN");
        JButton refresh = UiUtil.button("Yangilash", "Serverdan qayta yuklash");
        delete.setEnabled(user.isAdmin());

        add.addActionListener(e -> {
            Member m = MemberDialog.show(SwingUtilities.getWindowAncestor(this), null);
            if (m != null) Async.run(this, () -> conn.call(RequestType.ADD_MEMBER, m), r -> { });
        });
        edit.addActionListener(e -> edit());
        delete.addActionListener(e -> delete());
        refresh.addActionListener(e -> reload());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) edit();
            }
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        buttons.add(refresh);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    public void reload() {
        Async.run(this, () -> conn.<List<Member>>call(RequestType.GET_MEMBERS), model::setItems);
    }

    private Member selected() {
        int row = UiUtil.selectedModelRow(table);
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Avval jadvaldan a'zo tanlang");
            return null;
        }
        return model.getItem(row);
    }

    private void edit() {
        Member s = selected();
        if (s == null) return;
        Member m = MemberDialog.show(SwingUtilities.getWindowAncestor(this), s);
        if (m != null) Async.run(this, () -> conn.call(RequestType.UPDATE_MEMBER, m), r -> { });
    }

    private void delete() {
        Member s = selected();
        if (s == null) return;
        int answer = JOptionPane.showConfirmDialog(this, s.getFullName() + " o'chirilsinmi?",
                "Tasdiqlang", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            Async.run(this, () -> conn.call(RequestType.DELETE_MEMBER, s.getId()), r -> { });
        }
    }
}
