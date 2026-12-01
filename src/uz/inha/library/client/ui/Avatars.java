package uz.inha.library.client.ui;

import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** A'zolar uchun ism harflari yozilgan doira, kitoblar uchun rangli "muqova". */
public final class Avatars {

    private static final Color[] COLORS = {
            new Color(0x4F46E5), new Color(0x0891B2), new Color(0xD97706), new Color(0x16A34A),
            new Color(0xDB2777), new Color(0x7C3AED), new Color(0x0D9488), new Color(0xEA580C)};

    private Avatars() { }

    /** Bir xil matn har doim bir xil rang oladi. */
    static Color colorFor(String text) {
        return COLORS[Math.floorMod(text.hashCode(), COLORS.length)];
    }

    /** "Ali Valiyev" -> "AV", "Clean Code" -> "C". */
    static String initials(String text, boolean two) {
        String[] parts = text.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) return "?";
        String first = parts[0].substring(0, 1);
        if (!two || parts.length < 2) return first.toUpperCase();
        return (first + parts[parts.length - 1].charAt(0)).toUpperCase();
    }

    /** Jadval katakchasi uchun renderer: chapda belgi, keyin matn. */
    public static DefaultTableCellRenderer renderer(boolean person) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean sel,
                                                           boolean focus, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, value, sel, focus, row, col);
                String text = value == null ? "" : value.toString();
                l.setIcon(new AvatarIcon(text, person));
                l.setIconTextGap(10);
                return l;
            }
        };
    }

    /** Doira (odam) yoki kitob muqovasi shaklidagi kichik rasm. */
    static class AvatarIcon implements Icon {
        private final String text;
        private final boolean person;

        AvatarIcon(String text, boolean person) {
            this.text = text;
            this.person = person;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color color = colorFor(text);
            int w = getIconWidth(), h = getIconHeight();
            if (person) {
                g2.setColor(color);
                g2.fillOval(x, y, w, h);
            } else {
                // muqova: asosiy rang + chapda qorong'iroq "kitob orqasi"
                g2.setColor(color);
                g2.fillRoundRect(x, y, w, h, 6, 6);
                g2.setColor(color.darker());
                g2.fillRoundRect(x, y, 5, h, 4, 4);
                g2.setColor(new Color(255, 255, 255, 70));
                g2.drawLine(x + 8, y + h - 6, x + w - 4, y + h - 6);
            }
            String s = initials(text, person);
            g2.setColor(Color.WHITE);
            g2.setFont(c.getFont().deriveFont(Font.BOLD, person ? 11f : 12f));
            FontMetrics fm = g2.getFontMetrics();
            int tx = x + (w - fm.stringWidth(s)) / 2 + (person ? 0 : 2);
            int ty = y + (h + fm.getAscent() - fm.getDescent()) / 2 - (person ? 0 : 2);
            g2.drawString(s, tx, ty);
            g2.dispose();
        }

        @Override
        public int getIconWidth() { return person ? 28 : 22; }

        @Override
        public int getIconHeight() { return 28; }
    }
}
