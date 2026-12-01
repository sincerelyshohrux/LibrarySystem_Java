package uz.inha.library.client.ui;

import uz.inha.library.client.net.ServerConnection;
import uz.inha.library.common.model.Loan;
import uz.inha.library.common.model.Stats;
import uz.inha.library.common.net.RequestType;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** "Bosh sahifa": statistika kartalari, faollik lentasi, top kitoblar, muddati o'tganlar. */
public class DashboardPanel extends JPanel {

    private final ServerConnection conn;
    private final StatCard books = new StatCard("📚", "Kitoblar", Theme.ACCENT);
    private final StatCard available = new StatCard("✅", "Mavjud nusxalar", Theme.SUCCESS);
    private final StatCard loans = new StatCard("🔄", "Berilgan kitoblar", Theme.WARNING);
    private final StatCard members = new StatCard("👥", "A'zolar", Theme.INFO);
    private final DefaultListModel<String> activity = new DefaultListModel<>();
    private final JPanel topBooks = column();
    private final JPanel overdue = column();
    private final Charts.Donut genreChart = new Charts.Donut();
    private final Charts.Bars weekChart = new Charts.Bars();
    private static final String[] DAYS = {"Du", "Se", "Ch", "Pa", "Ju", "Sh", "Ya"};

    public DashboardPanel(ServerConnection conn) {
        super(new BorderLayout(0, 16));
        this.conn = conn;
        setOpaque(false);

        JPanel cards = new JPanel(new GridLayout(1, 4, 16, 0));
        cards.setOpaque(false);
        cards.add(books);
        cards.add(available);
        cards.add(loans);
        cards.add(members);

        JList<String> list = new JList<>(activity);
        list.setOpaque(false);
        list.setCellRenderer(new ActivityRenderer());
        JScrollPane activityScroll = new JScrollPane(list);
        activityScroll.setBorder(BorderFactory.createEmptyBorder());
        activityScroll.setOpaque(false);
        activityScroll.getViewport().setOpaque(false);

        JPanel charts = new JPanel(new GridLayout(1, 3, 16, 0));
        charts.setOpaque(false);
        charts.add(section("📊  Janrlar bo'yicha", genreChart));
        charts.add(section("📈  Oxirgi 7 kunda berilgan", weekChart));
        charts.add(section("🏆  Eng ko'p o'qilgan", topBooks));

        JPanel lists = new JPanel(new GridLayout(1, 2, 16, 0));
        lists.setOpaque(false);
        lists.add(section("⚡  So'nggi faollik (real vaqtda)", activityScroll));
        lists.add(section("⏰  Muddati o'tgan kitoblar", overdue));

        JPanel bottom = new JPanel(new GridLayout(2, 1, 0, 16));
        bottom.setOpaque(false);
        bottom.add(charts);
        bottom.add(lists);

        add(cards, BorderLayout.NORTH);
        add(bottom, BorderLayout.CENTER);
        addActivity("Siz tizimga kirdingiz");
    }

    /** Serverdan kelgan o'zgarishni lentaga yozadi (eng yangisi tepada). */
    public void addActivity(String text) {
        activity.add(0, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + "|" + text);
        if (activity.size() > 50) activity.remove(50);
    }

    public void reload() {
        Async.run(this, () -> new Object[]{
                conn.<Stats>call(RequestType.GET_STATS),
                conn.<List<Loan>>call(RequestType.GET_LOANS)}, data -> {
            Stats s = (Stats) data[0];
            @SuppressWarnings("unchecked") List<Loan> all = (List<Loan>) data[1];

            books.set(s.getTitles(), "jami " + s.getTotalCopies() + " ta nusxa");
            int percent = s.getTotalCopies() == 0 ? 0 : s.getAvailableCopies() * 100 / s.getTotalCopies();
            available.set(s.getAvailableCopies(), percent + "% javonda");
            loans.set(s.getActiveLoans(), s.getOverdueLoans() == 0
                    ? "kechikkan yo'q" : s.getOverdueLoans() + " tasi kechikkan");
            loans.setHintColor(s.getOverdueLoans() == 0 ? Theme.MUTED : Theme.DANGER);
            members.set(s.getMembers(), "faol a'zolar");

            genreChart.setData(s.getGenres());
            Map<String, Integer> week = new LinkedHashMap<>();
            s.getLastWeek().forEach((day, n) -> week.put(
                    day.equals(LocalDate.now()) ? "Bugun" : DAYS[day.getDayOfWeek().ordinal()], n));
            weekChart.setData(week);
            fillTopBooks(s.getTopBooks());
            fillOverdue(all.stream().filter(Loan::isOverdue).toList());
        });
    }

    private void fillTopBooks(Map<String, Integer> top) {
        topBooks.removeAll();
        int max = top.values().stream().mapToInt(Integer::intValue).max().orElse(1);
        int rank = 1;
        for (Map.Entry<String, Integer> e : top.entrySet()) {
            JLabel name = new JLabel(rank++ + ".  " + e.getKey());
            JProgressBar bar = new JProgressBar(0, max);
            bar.setValue(e.getValue());
            bar.putClientProperty("FlatLaf.style", "arc:999; foreground:#4F46E5");
            bar.setPreferredSize(new Dimension(70, 8));
            JLabel times = Theme.muted(e.getValue() + "×");
            JPanel right = new JPanel(new BorderLayout(8, 0));
            right.setOpaque(false);
            right.add(bar, BorderLayout.CENTER);
            right.add(times, BorderLayout.EAST);
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setOpaque(false);
            row.add(name, BorderLayout.CENTER);
            row.add(right, BorderLayout.EAST);
            addRow(topBooks, row);
        }
        if (top.isEmpty()) addRow(topBooks, Theme.muted("Hali hech kim kitob olmagan"));
        topBooks.revalidate();
        topBooks.repaint();
    }

    private void fillOverdue(List<Loan> list) {
        overdue.removeAll();
        for (Loan l : list) {
            long days = ChronoUnit.DAYS.between(l.getDueDate(), LocalDate.now());
            JLabel text = new JLabel("<html><b>" + l.getBookTitle() + "</b> — " + l.getMemberName() + "</html>");
            JLabel late = new JLabel(days + " kun kechikdi");
            late.setForeground(Theme.DANGER);
            JPanel row = new JPanel(new BorderLayout(12, 0));
            row.setOpaque(false);
            row.add(text, BorderLayout.CENTER);
            row.add(late, BorderLayout.EAST);
            addRow(overdue, row);
        }
        if (list.isEmpty()) addRow(overdue, Theme.muted("Hammasi o'z vaqtida qaytarilyapti 👍"));
        overdue.revalidate();
        overdue.repaint();
    }

    // ---------- kichik qismlar ----------

    private static JPanel column() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        return p;
    }

    private static void addRow(JPanel column, JComponent row) {
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        column.add(row);
        column.add(Box.createVerticalStrut(6));
    }

    private static Theme.Card section(String title, JComponent content) {
        JPanel inner = new JPanel(new BorderLayout(0, 12));
        inner.setOpaque(false);
        inner.add(Theme.title(title, 16f), BorderLayout.NORTH);
        inner.add(content, BorderLayout.CENTER);
        Theme.Card card = new Theme.Card(inner);
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        return card;
    }

    /** Bitta raqamli statistika kartasi. */
    private static class StatCard extends Theme.Card {
        private final JLabel value = new JLabel("—");
        private final JLabel hint = Theme.muted(" ");

        StatCard(String icon, String title, Color color) {
            super(null);
            setLayout(new BorderLayout(14, 0));
            setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

            JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER) {
                @Override
                protected void paintComponent(java.awt.Graphics g) {
                    java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                    g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                            java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 40));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            iconLabel.setFont(iconLabel.getFont().deriveFont(24f));
            iconLabel.setPreferredSize(new Dimension(54, 54));

            value.setFont(value.getFont().deriveFont(Font.BOLD, 30f));
            JLabel titleLabel = Theme.muted(title);
            JPanel text = new JPanel(new GridLayout(3, 1));
            text.setOpaque(false);
            text.add(titleLabel);
            text.add(value);
            text.add(hint);

            JPanel iconWrap = new JPanel(new BorderLayout());
            iconWrap.setOpaque(false);
            iconWrap.add(iconLabel, BorderLayout.NORTH);
            add(iconWrap, BorderLayout.WEST);
            add(text, BorderLayout.CENTER);
        }

        void set(int number, String hintText) {
            value.setText(String.valueOf(number));
            hint.setText(hintText);
        }

        void setHintColor(Color c) {
            hint.setForeground(c);
        }
    }

    /** Lenta qatori: vaqt (kulrang) + matn. */
    private static class ActivityRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean sel, boolean focus) {
            String[] parts = value.toString().split("\\|", 2);
            JLabel l = (JLabel) super.getListCellRendererComponent(list, "", index, false, false);
            l.setText("<html><span style='color:#94A3B8'>" + parts[0] + "</span>&nbsp;&nbsp;&nbsp;" + parts[1] + "</html>");
            l.setOpaque(false);
            l.setBorder(BorderFactory.createEmptyBorder(6, 2, 6, 2));
            return l;
        }
    }
}
