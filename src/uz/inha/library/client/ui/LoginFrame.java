package uz.inha.library.client.ui;

import uz.inha.library.client.net.ServerConnection;
import uz.inha.library.common.model.User;
import uz.inha.library.common.net.LoginData;
import uz.inha.library.common.net.Protocol;
import uz.inha.library.common.net.RequestType;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Kirish oynasi: server manzili + login + parol. */
public class LoginFrame extends JFrame {

    private final JTextField host = new JTextField(Protocol.DEFAULT_HOST, 18);
    private final JTextField port = new JTextField(String.valueOf(Protocol.DEFAULT_PORT), 18);
    private final JTextField username = new JTextField("admin", 18);
    private final JPasswordField password = new JPasswordField(18);
    private final JButton login = new JButton("Kirish");
    private final JLabel message = new JLabel(" ", SwingConstants.CENTER);

    public LoginFrame() {
        super("Kutubxona — Kirish");

        JLabel title = new JLabel("Kutubxona tizimi", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, title.getFont().getSize() + 10f));
        JLabel hint = new JLabel("Test: admin / admin123   yoki   librarian / lib123", SwingConstants.CENTER);
        hint.putClientProperty("FlatLaf.styleClass", "small");
        password.putClientProperty("JPasswordField.showRevealButton", true);
        login.putClientProperty("JButton.buttonType", "default");

        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        p.add(title, c);
        c.gridy = 1;
        p.add(hint, c);

        c.gridwidth = 1;
        addRow(p, c, 2, "Server:", host);
        addRow(p, c, 3, "Port:", port);
        addRow(p, c, 4, "Login:", username);
        addRow(p, c, 5, "Parol:", password);

        c.gridx = 0; c.gridy = 6; c.gridwidth = 2;
        p.add(login, c);
        c.gridy = 7;
        p.add(message, c);

        login.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(login);

        setContentPane(p);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void addRow(JPanel p, GridBagConstraints c, int row, String label, java.awt.Component field) {
        c.gridy = row;
        c.gridx = 0;
        c.weightx = 0;
        p.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        p.add(field, c);
    }

    private void doLogin() {
        int portNumber;
        try {
            portNumber = Integer.parseInt(port.getText().trim());
        } catch (NumberFormatException e) {
            message.setText("Port raqam bo'lishi kerak");
            return;
        }
        if (username.getText().isBlank() || password.getPassword().length == 0) {
            message.setText("Login va parolni kiriting");
            return;
        }

        login.setEnabled(false);
        message.setText("Ulanmoqda...");
        ServerConnection conn = new ServerConnection(host.getText().trim(), portNumber);
        LoginData data = new LoginData(username.getText().trim(), new String(password.getPassword()));

        Async.run(this, () -> {
            try {
                conn.connect();
            } catch (java.io.IOException e) {
                throw new Exception("Serverga ulanib bo'lmadi (" + conn.getAddress() + "). Server ishlayaptimi?");
            }
            try {
                return conn.<User>call(RequestType.LOGIN, data);
            } catch (Exception e) {
                conn.close();
                throw e;
            }
        }, user -> {
            new MainFrame(conn, user).setVisible(true);
            dispose();
        }, () -> {
            // xato bo'lsa ham, muvaffaqiyat bo'lsa ham tugmani qayta yoqamiz
            login.setEnabled(true);
            message.setText(" ");
        });
    }
}
