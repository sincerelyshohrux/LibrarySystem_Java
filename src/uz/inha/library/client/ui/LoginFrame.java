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
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

/** Kirish oynasi: chapda rangli banner, o'ngda forma. */
public class LoginFrame extends JFrame {

    private final JTextField host = new JTextField(Protocol.DEFAULT_HOST);
    private final JTextField port = new JTextField(String.valueOf(Protocol.DEFAULT_PORT));
    private final JTextField username = new JTextField("admin");
    private final JPasswordField password = new JPasswordField();
    private final JButton login = Theme.primary("Kirish");
    private final JLabel message = new JLabel(" ");

    public LoginFrame() {
        super("Kutubxona — Kirish");

        password.putClientProperty("JPasswordField.showRevealButton", true);
        password.putClientProperty("JTextField.placeholderText", "Parolni kiriting");
        username.putClientProperty("JTextField.placeholderText", "Login");
        message.setForeground(Theme.DANGER);

        // --- o'ng: forma ---
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(40, 44, 36, 44));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 4, 0);

        int row = 0;
        c.gridy = row++;
        form.add(Theme.title("Xush kelibsiz 👋", 26f), c);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 24, 0);
        form.add(Theme.muted("Davom etish uchun tizimga kiring"), c);

        c.insets = new Insets(0, 0, 4, 0);
        c.gridy = row++;
        form.add(new JLabel("Login"), c);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 14, 0);
        form.add(username, c);

        c.insets = new Insets(0, 0, 4, 0);
        c.gridy = row++;
        form.add(new JLabel("Parol"), c);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 14, 0);
        form.add(password, c);

        JPanel server = new JPanel(new GridLayout(1, 2, 10, 0));
        server.add(labeled("Server", host));
        server.add(labeled("Port", port));
        c.gridy = row++;
        c.insets = new Insets(0, 0, 22, 0);
        form.add(server, c);

        c.gridy = row++;
        c.insets = new Insets(0, 0, 10, 0);
        login.setPreferredSize(new Dimension(0, 42));
        form.add(login, c);
        c.gridy = row++;
        form.add(message, c);
        c.gridy = row;
        JLabel hint = Theme.muted("Test: admin / admin123   •   librarian / lib123");
        hint.setFont(hint.getFont().deriveFont(13f));
        form.add(hint, c);

        login.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(login);

        JPanel root = new JPanel(new BorderLayout());
        root.add(new Banner(), BorderLayout.WEST);
        root.add(form, BorderLayout.CENTER);
        setContentPane(root);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 520);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private static JPanel labeled(String label, Component field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(new JLabel(label), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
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
        login.setText("Ulanmoqda...");
        message.setText(" ");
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
            login.setText("Kirish");
        });
    }

    /** Chap tomondagi rangli (gradient) banner. */
    private static class Banner extends JPanel {
        Banner() {
            super(new GridBagLayout());
            setPreferredSize(new Dimension(340, 0));

            JLabel icon = new JLabel("📚", SwingConstants.CENTER);
            icon.setFont(icon.getFont().deriveFont(72f));
            JLabel title = new JLabel("Kutubxona tizimi", SwingConstants.CENTER);
            title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));
            title.setForeground(Color.WHITE);
            JLabel sub = new JLabel("<html><center>Kitoblar, a'zolar va berish<br>bir joyda — real vaqtda</center></html>",
                    SwingConstants.CENTER);
            sub.setForeground(new Color(0xE0E7FF));
            JLabel course = new JLabel("SOC2030 • Inha University", SwingConstants.CENTER);
            course.setForeground(new Color(0xC7D2FE));
            course.setFont(course.getFont().deriveFont(13f));

            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0;
            c.insets = new Insets(6, 20, 6, 20);
            c.gridy = 0;
            add(icon, c);
            c.gridy = 1;
            add(title, c);
            c.gridy = 2;
            add(sub, c);
            c.gridy = 3;
            c.insets = new Insets(40, 20, 6, 20);
            add(course, c);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, new Color(0x4F46E5), getWidth(), getHeight(), new Color(0x7C3AED)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }
}
