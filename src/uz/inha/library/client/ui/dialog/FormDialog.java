package uz.inha.library.client.ui.dialog;

import uz.inha.library.client.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;

/** "Yorliq: maydon" ko'rinishidagi oddiy modal forma uchun asosiy klass. */
public abstract class FormDialog extends JDialog {

    private final JPanel form = new JPanel(new GridBagLayout());
    private int row;
    protected boolean saved;

    protected FormDialog(Window owner, String title) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        form.setBorder(BorderFactory.createEmptyBorder(22, 24, 10, 24));

        JButton save = Theme.primary("Saqlash");
        JButton cancel = Theme.secondary("Bekor qilish");
        save.addActionListener(e -> {
            String error = validateForm();
            if (error != null) {
                JOptionPane.showMessageDialog(this, error, "Tekshiring", JOptionPane.WARNING_MESSAGE);
                return;
            }
            saved = true;
            dispose();
        });
        cancel.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));
        buttons.add(cancel);
        buttons.add(save);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(save);
    }

    protected void addField(String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 4, 6, 10);
        c.gridy = row;
        c.gridx = 0;
        c.anchor = GridBagConstraints.LINE_END;
        form.add(new JLabel(label), c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.LINE_START;
        form.add(field, c);
        row++;
    }

    /** null = hammasi to'g'ri, aks holda xato matni. */
    protected abstract String validateForm();

    protected void showDialog() {
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(getOwner());
        setVisible(true); // modal: yopilguncha shu yerda kutadi
    }
}
