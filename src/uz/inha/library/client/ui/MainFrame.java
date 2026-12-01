package uz.inha.library.client.ui;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import uz.inha.library.client.net.DataChangeListener;
import uz.inha.library.client.net.ServerConnection;
import uz.inha.library.common.model.User;
import uz.inha.library.common.net.ServerEvent;

import javax.swing.BorderFactory;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Asosiy oyna. Serverdan keladigan o'zgarishlarni kuzatadi (Observer). */
public class MainFrame extends JFrame implements DataChangeListener {

    private final ServerConnection conn;
    private final BooksPanel booksPanel;
    private final MembersPanel membersPanel;
    private final LoansPanel loansPanel;
    private final JLabel status = new JLabel();

    public MainFrame(ServerConnection conn, User user) {
        super("Kutubxona tizimi — " + user.getUsername());
        this.conn = conn;

        booksPanel = new BooksPanel(conn, user);
        membersPanel = new MembersPanel(conn, user);
        loansPanel = new LoansPanel(conn);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("📚  Kitoblar", booksPanel);
        tabs.addTab("👤  A'zolar", membersPanel);
        tabs.addTab("🔄  Berish / Qaytarish", loansPanel);
        booksPanel.setOnIssueRequested(() -> {
            tabs.setSelectedComponent(loansPanel);
            loansPanel.issueBook(booksPanel.getSelectedBook());
        });

        // sarlavha
        JLabel title = new JLabel("Kutubxona tizimi");
        title.setFont(title.getFont().deriveFont(Font.BOLD, title.getFont().getSize() + 8f));
        JLabel who = new JLabel(user.getUsername() + "  •  " + user.getRole()
                + "  •  server " + conn.getAddress());
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 4, 16));
        header.add(title, BorderLayout.WEST);
        header.add(who, BorderLayout.EAST);

        // holat qatori
        status.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        status.setText("Serverga ulandi: " + conn.getAddress());

        setJMenuBar(createMenu());
        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        conn.addListener(this);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                conn.close();
                System.exit(0);
            }
        });

        setSize(1100, 680);
        setMinimumSize(new java.awt.Dimension(800, 500));
        setLocationByPlatform(true);

        booksPanel.reload();
        membersPanel.reload();
        loansPanel.reload();
    }

    private JMenuBar createMenu() {
        JMenu view = new JMenu("Ko'rinish");
        JCheckBoxMenuItem dark = new JCheckBoxMenuItem("Tungi rejim");
        dark.addActionListener(e -> {
            if (dark.isSelected()) FlatDarkLaf.setup(); else FlatLightLaf.setup();
            FlatLaf.updateUI();
        });
        view.add(dark);

        JMenu help = new JMenu("Yordam");
        JMenuItem about = new JMenuItem("Dastur haqida");
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Kutubxona tizimi\nSOC2030 — Application Programming in Java\n\n"
                        + "Client–server (TCP socket) • SQLite (JDBC) • Swing",
                "Dastur haqida", JOptionPane.INFORMATION_MESSAGE));
        help.add(about);

        JMenuBar bar = new JMenuBar();
        bar.add(view);
        bar.add(help);
        return bar;
    }

    /** Server "ma'lumot o'zgardi" desa — tegishli jadvalni yangilaymiz. */
    @Override
    public void onDataChanged(ServerEvent event) {
        switch (event.getType()) {
            case BOOKS_CHANGED -> booksPanel.reload();
            case MEMBERS_CHANGED -> membersPanel.reload();
            case LOANS_CHANGED -> loansPanel.reload();
        }
        status.setText(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                + "  •  " + event.getDescription() + "  →  jadval yangilandi");
    }

    @Override
    public void onDisconnected() {
        JOptionPane.showMessageDialog(this, "Server bilan aloqa uzildi. Dastur yopiladi.",
                "Aloqa uzildi", JOptionPane.ERROR_MESSAGE);
        dispose();
    }
}
