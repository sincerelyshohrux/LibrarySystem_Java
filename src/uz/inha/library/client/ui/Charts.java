package uz.inha.library.client.ui;

import javax.swing.JComponent;
import javax.swing.Timer;
import javax.swing.UIManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Java2D bilan chizilgan oddiy grafiklar (tashqi kutubxonasiz). */
public final class Charts {

    public static final Color[] PALETTE = {
            new Color(0x4F46E5), new Color(0x0891B2), new Color(0xD97706),
            new Color(0x16A34A), new Color(0xDB2777), new Color(0x7C3AED)};

    private Charts() { }

    /** Ma'lumot kelganda 0 dan 1 gacha o'sib chiqadigan grafik asosi. */
    private abstract static class Animated extends JComponent {
        protected final LinkedHashMap<String, Integer> data = new LinkedHashMap<>();
        protected float progress = 1f;
        private final Timer timer = new Timer(15, e -> {
            progress = Math.min(1f, progress + 0.05f);
            if (progress >= 1f) ((Timer) e.getSource()).stop();
            repaint();
        });

        public void setData(Map<String, Integer> values) {
            boolean changed = !data.equals(values);
            data.clear();
            data.putAll(values);
            if (changed) {
                progress = 0f;
                timer.restart();
            }
            repaint();
        }

        protected Graphics2D smooth(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(UIManager.getFont("defaultFont").deriveFont(13f));
            return g2;
        }

        protected Color text() {
            return UIManager.getColor("Label.foreground");
        }
    }

    /** Doiraviy (donut) grafik: chapda halqa, o'ngda izoh. */
    public static class Donut extends Animated {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            int total = data.values().stream().mapToInt(Integer::intValue).sum();
            int size = Math.min(getHeight() - 4, getWidth() / 2 - 10);
            if (size < 40 || total == 0) {
                g2.dispose();
                return;
            }
            int x = 2, y = (getHeight() - size) / 2;
            int thick = Math.max(14, size / 6);

            // halqa bo'laklari
            g2.setStroke(new BasicStroke(thick, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
            double start = 90;
            int i = 0;
            for (int v : data.values()) {
                double extent = -360.0 * v / total * progress;
                g2.setColor(PALETTE[i++ % PALETTE.length]);
                g2.draw(new Arc2D.Double(x + thick / 2.0, y + thick / 2.0, size - thick, size - thick,
                        start, extent, Arc2D.OPEN));
                start += extent;
            }

            // o'rtadagi jami son
            String num = String.valueOf(total);
            g2.setColor(text());
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, size / 4.5f));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(num, x + (size - fm.stringWidth(num)) / 2, y + size / 2 + fm.getAscent() / 2 - 6);
            g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 12f));
            fm = g2.getFontMetrics();
            g2.setColor(Theme.MUTED);
            g2.drawString("kitob", x + (size - fm.stringWidth("kitob")) / 2, y + size / 2 + 22);

            // izoh (legend)
            g2.setFont(UIManager.getFont("defaultFont").deriveFont(13f));
            fm = g2.getFontMetrics();
            int lx = x + size + 22;
            int ly = (getHeight() - data.size() * 24) / 2 + 16;
            i = 0;
            for (Map.Entry<String, Integer> e : data.entrySet()) {
                g2.setColor(PALETTE[i++ % PALETTE.length]);
                g2.fillRoundRect(lx, ly - 10, 10, 10, 4, 4);
                g2.setColor(text());
                g2.drawString(e.getKey(), lx + 18, ly);
                String pct = (e.getValue() * 100 / total) + "%";
                g2.setColor(Theme.MUTED);
                g2.drawString(pct, getWidth() - fm.stringWidth(pct) - 4, ly);
                ly += 24;
            }
            g2.dispose();
        }
    }

    /** Ustunli grafik: har kun uchun bitta ustun, ustida qiymat. */
    public static class Bars extends Animated {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            if (data.isEmpty()) {
                g2.dispose();
                return;
            }
            FontMetrics fm = g2.getFontMetrics();
            int max = Math.max(1, data.values().stream().mapToInt(Integer::intValue).max().orElse(1));
            int labelH = fm.getHeight() + 4;
            int top = fm.getHeight() + 2;
            int chartH = getHeight() - labelH - top;
            int n = data.size();
            float slot = getWidth() / (float) n;
            int barW = (int) Math.min(34, slot * 0.55f);

            // fon chiziqlari
            g2.setColor(Theme.isDark() ? new Color(0x34383F) : new Color(0xE2E8F0));
            for (int k = 0; k <= 2; k++) {
                int ly = top + chartH * k / 2;
                g2.drawLine(0, ly, getWidth(), ly);
            }

            List<String> keys = new ArrayList<>(data.keySet());
            for (int i = 0; i < n; i++) {
                int v = data.get(keys.get(i));
                int h = Math.round(chartH * v / (float) max * progress);
                int cx = Math.round(slot * i + slot / 2);
                boolean last = i == n - 1;
                Color c = last ? Theme.ACCENT : new Color(0x818CF8);
                if (v > 0) {
                    g2.setColor(c);
                    g2.fillRoundRect(cx - barW / 2, top + chartH - h, barW, h, 8, 8);
                    g2.fillRect(cx - barW / 2, top + chartH - Math.min(h, 4), barW, Math.min(h, 4));
                }
                String num = String.valueOf(v);
                g2.setColor(v > 0 ? text() : Theme.MUTED);
                g2.drawString(num, cx - fm.stringWidth(num) / 2, top + chartH - h - 4);
                String day = keys.get(i);
                g2.setColor(last ? Theme.ACCENT : Theme.MUTED);
                g2.drawString(day, cx - fm.stringWidth(day) / 2, getHeight() - 4);
            }
            g2.dispose();
        }
    }
}
