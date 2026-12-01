package uz.inha.library.client.ui;

import uz.inha.library.client.net.DataChangeListener;
import uz.inha.library.client.net.ServerConnection;
import uz.inha.library.common.model.User;
import uz.inha.library.common.net.ServerEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Asosiy oyna: chapda menyu, o'ngda sahifalar. Serverdagi o'zgarishlarni kuzatadi (Observer). */
public class MainFrame extends JFrame implements DataChangeListener {

    private final ServerConnection conn;
    private final DashboardPanel dashboard;
    private final BooksPanel booksPanel;
    private final MembersPanel membersPanel;
    private final LoansPanel loansPanel;

    private final CardLayout pages = new CardLayout();
    private final JPanel pageHolder = new JPanel(pages);
    private final JLabel pageTitle = Theme.title("", 26f);
    private final JLabel pageSubtitle = Theme.muted("");
    private final JLabel status = Theme.muted("");
    private final ButtonGroup navGroup = new ButtonGroup();
    private JToggleButton loansNav;
    private boolean loggingOut;
    private final String username;

    public MainFrame(ServerConnection conn, User user) {
        super("Kutubxona tizimi — " + user.getUsername());
        this.conn = conn;
        this.username = user.getUsername();

        dashboard = new DashboardPanel(conn);
        booksPanel = new BooksPanel(conn, user);
        membersPanel = new MembersPanel(conn, user);
        loansPanel = new LoansPanel(conn);
        pageHolder.setOpaque(false);

        // --- chap menyu ---
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 14, 18, 14));
        sidebar.setPreferredSize(new Dimension(240, 0));

        JLabel logo = new JLabel("📚  Kutubxona");
        logo.setFont(logo.getFont().deriveFont(Font.BOLD, 21f));
        logo.setForeground(Color.WHITE);
        JLabel tagline = new JLabel("Boshqaruv paneli");
        tagline.setForeground(new Color(0x94A3B8));
        addToSidebar(sidebar, logo, 4);
        addToSidebar(sidebar, tagline, 28);

        JToggleButton home = addPage(sidebar, "🏠   Bosh sahifa", dashboard,
                "Bosh sahifa", "Kutubxona holati real vaqtda");
        addPage(sidebar, "📖   Kitoblar", booksPanel,
                "Kitoblar", "Barcha kitoblar: qidirish, qo'shish va tahrirlash");
        addPage(sidebar, "👥   A'zolar", membersPanel,
                "A'zolar", "Kutubxonadan kitob oladigan a'zolar");
        loansNav = addPage(sidebar, "🔄   Berish / Qaytarish", loansPanel,
                "Berish / Qaytarish", "Berilgan kitoblar va qaytarish muddatlari");

        sidebar.add(Box.createVerticalGlue());

        JLabel who = new JLabel("👤  " + user.getUsername());
        who.setForeground(Color.WHITE);
        who.setFont(who.getFont().deriveFont(Font.BOLD));
        JLabel role = new JLabel(user.isAdmin() ? "Administrator" : "Kutubxonachi");
        role.setForeground(new Color(0x94A3B8));
        addToSidebar(sidebar, who, 2);
        addToSidebar(sidebar, role, 14);

        JButton darkMode = sidebarButton(Theme.isDark() ? "☀️   Yorug' rejim" : "🌙   Tungi rejim");
        darkMode.addActionListener(e -> {
            Theme.toggleDark();
            darkMode.setText(Theme.isDark() ? "☀️   Yorug' rejim" : "🌙   Tungi rejim");
        });
        JButton logout = sidebarButton("⎋   Chiqish");
        logout.addActionListener(e -> logout());
        addToSidebar(sidebar, darkMode, 6);
        addToSidebar(sidebar, logout, 0);

        // --- o'ng tomon ---
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        header.add(pageTitle, BorderLayout.NORTH);
        header.add(pageSubtitle, BorderLayout.SOUTH);

        JLabel dot = new JLabel("●");
        dot.setForeground(Theme.SUCCESS);
        JPanel statusBar = new JPanel(new BorderLayout(8, 0));
        statusBar.setOpaque(false);
        statusBar.add(dot, BorderLayout.WEST);
        statusBar.add(status, BorderLayout.CENTER);
        status.setText("Serverga ulangan · " + conn.getAddress());

        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBorder(BorderFactory.createEmptyBorder(26, 28, 16, 28));
        content.add(header, BorderLayout.NORTH);
        content.add(pageHolder, BorderLayout.CENTER);
        content.add(statusBar, BorderLayout.SOUTH);

        setJMenuBar(createMenu());
        setLayout(new BorderLayout());
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        booksPanel.setOnIssueRequested(() -> {
            loansNav.doClick();
            loansPanel.issueBook(booksPanel.getSelectedBook());
        });
        home.doClick();

        conn.addListener(this);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                conn.close();
                if (!loggingOut) System.exit(0);
            }
        });

        setSize(1280, 780);
        setMinimumSize(new Dimension(1000, 620));
        setLocationRelativeTo(null);

        dashboard.reload();
        booksPanel.reload();
        membersPanel.reload();
        loansPanel.reload();
    }

    private JToggleButton addPage(JPanel sidebar, String label, JComponent page, String title, String subtitle) {
        pageHolder.add(page, label);
        JToggleButton b = new JToggleButton(label);
        b.putClientProperty("FlatLaf.style", "background:#0F172A; foreground:#CBD5E1; selectedBackground:#4F46E5;"
                + "selectedForeground:#FFFFFF; hoverBackground:#1E293B; pressedBackground:#1E293B;"
                + "borderWidth:0; focusWidth:0; arc:12; margin:11,14,11,14");
        b.setHorizontalAlignment(JToggleButton.LEFT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> {
            pages.show(pageHolder, label);
            pageTitle.setText(title);
            pageSubtitle.setText(subtitle);
        });
        navGroup.add(b);
        addToSidebar(sidebar, b, 6);
        return b;
    }

    private static JButton sidebarButton(String text) {
        JButton b = new JButton(text);
        b.putClientProperty("FlatLaf.style", "background:#1E293B; foreground:#E2E8F0; hoverBackground:#334155;"
                + "borderWidth:0; focusWidth:0; arc:12; margin:9,14,9,14");
        b.setHorizontalAlignment(JButton.LEFT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static void addToSidebar(JPanel sidebar, JComponent c, int gapAfter) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        sidebar.add(c);
        if (gapAfter > 0) sidebar.add(Box.createVerticalStrut(gapAfter));
    }

    private JMenuBar createMenu() {
        JMenu help = new JMenu("Yordam");
        JMenuItem about = new JMenuItem("Dastur haqida");
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Kutubxona tizimi\nSOC2030 — Application Programming in Java\n\n"
                        + "Client–server (TCP socket) • SQLite (JDBC) • Swing",
                "Dastur haqida", JOptionPane.INFORMATION_MESSAGE));
        help.add(about);
        JMenuBar bar = new JMenuBar();
        bar.add(help);
        return bar;
    }

    private void logout() {
        loggingOut = true;
        conn.removeListener(this);
        dispose();
        new LoginFrame().setVisible(true);
    }

    /** Server "ma'lumot o'zgardi" desa — tegishli sahifalarni yangilaymiz. */
    @Override
    public void onDataChanged(ServerEvent event) {
        if (event.has(ServerEvent.Type.BOOKS_CHANGED)) booksPanel.reload();
        if (event.has(ServerEvent.Type.MEMBERS_CHANGED)) membersPanel.reload();
        if (event.has(ServerEvent.Type.LOANS_CHANGED)) loansPanel.reload();
        dashboard.reload();
        dashboard.addActivity(event.getDescription());
        showToast(event);
        status.setText("Serverga ulangan · " + conn.getAddress() + "   —   "
                + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + "  " + event.getDescription());
    }

    /** O'zgarish turiga qarab rangli xabar chiqaradi. */
    private void showToast(ServerEvent event) {
        String desc = event.getDescription();
        String title = desc.startsWith(username + " ") ? "Bajarildi ✓" : "Boshqa foydalanuvchi";
        if (desc.endsWith("kitob berdi") || desc.endsWith("qabul qildi")) {
            Toast.show(this, "🔄", title, desc, Theme.ACCENT);
        } else if (event.has(ServerEvent.Type.MEMBERS_CHANGED)) {
            Toast.show(this, "👥", title, desc, Theme.INFO);
        } else {
            Toast.show(this, "📚", title, desc, Theme.SUCCESS);
        }
    }

    @Override
    public void onDisconnected() {
        JOptionPane.showMessageDialog(this, "Server bilan aloqa uzildi. Dastur yopiladi.",
                "Aloqa uzildi", JOptionPane.ERROR_MESSAGE);
        dispose();
    }
}
