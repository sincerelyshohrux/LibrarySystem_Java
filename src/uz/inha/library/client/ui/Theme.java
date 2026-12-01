package uz.inha.library.client.ui;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Map;

/** Dastur ranglari va umumiy ko'rinish elementlari (kartalar, tugmalar, belgilar). */
public final class Theme {

    public static final Color ACCENT = new Color(0x4F46E5);
    public static final Color SIDEBAR = new Color(0x0F172A);
    public static final Color SUCCESS = new Color(0x16A34A);
    public static final Color WARNING = new Color(0xD97706);
    public static final Color DANGER = new Color(0xDC2626);
    public static final Color INFO = new Color(0x0891B2);
    public static final Color MUTED = new Color(0x64748B);

    private static boolean dark;

    private Theme() { }

    /** Look-and-feel'ni o'rnatadi (yorug' yoki tungi rejim). */
    public static void install(boolean darkMode) {
        dark = darkMode;
        FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", "#4F46E5"));
        if (darkMode) FlatMacDarkLaf.setup(); else FlatMacLightLaf.setup();

        UIManager.put("defaultFont", UIManager.getFont("defaultFont").deriveFont(15f));
        // ColorUIResource — tungi rejimga o'tganda ranglar to'g'ri almashishi uchun
        UIManager.put("Panel.background", new ColorUIResource(darkMode ? 0x1B1D22 : 0xF1F5F9));
        UIManager.put("Table.background", new ColorUIResource(darkMode ? 0x22252B : 0xFFFFFF));
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new java.awt.Dimension(0, 1));
        UIManager.put("TableHeader.height", 38);
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 10);
    }

    public static boolean isDark() { return dark; }

    public static void toggleDark() {
        install(!dark);
        FlatLaf.updateUI();
    }

    // ---------- tugmalar ----------

    public static JButton primary(String text) {
        return styled(text, "background:#4F46E5; foreground:#FFFFFF; hoverBackground:#4338CA;"
                + "pressedBackground:#3730A3; borderWidth:0; focusWidth:0; font:bold; margin:7,16,7,16");
    }

    public static JButton secondary(String text) {
        return styled(text, "focusWidth:0; margin:7,14,7,14");
    }

    public static JButton danger(String text) {
        return styled(text, "foreground:#DC2626; focusWidth:0; margin:7,14,7,14");
    }

    private static JButton styled(String text, String style) {
        JButton b = new JButton(text);
        b.putClientProperty("FlatLaf.style", style);
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return b;
    }

    // ---------- matnlar ----------

    public static JLabel title(String text, float size) {
        JLabel l = new JLabel(text);
        l.setFont(l.getFont().deriveFont(Font.BOLD, size));
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(MUTED);
        return l;
    }

    // ---------- karta ----------

    /** Oq, burchaklari yumaloq panel. */
    public static class Card extends JPanel {
        public Card(JComponent content) {
            super(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
            if (content != null) add(content, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(UIManager.getColor("Table.background"));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.setColor(dark ? new Color(0x34383F) : new Color(0xE2E8F0));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.dispose();
        }
    }

    // ---------- rangli belgi (badge) ----------

    /** Jadval katakchasida yumaloq rangli yozuv chizadi. */
    public static class Badge extends JLabel {
        private Color color = MUTED;
        private Color rowBackground;

        public Badge() {
            setHorizontalAlignment(CENTER);
        }

        public void set(String text, Color color, Color rowBackground) {
            setText(text);
            this.color = color;
            this.rowBackground = rowBackground;
            setFont(UIManager.getFont("defaultFont").deriveFont(Font.BOLD, 13f));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (rowBackground != null) {
                g2.setColor(rowBackground);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
            FontMetrics fm = g2.getFontMetrics(getFont());
            int w = fm.stringWidth(getText()) + 22;
            int h = 24;
            int x = (getWidth() - w) / 2;
            int y = (getHeight() - h) / 2;
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 36));
            g2.fillRoundRect(x, y, w, h, h, h);
            g2.setColor(color);
            g2.setFont(getFont());
            g2.drawString(getText(), x + 11, y + (h + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}
