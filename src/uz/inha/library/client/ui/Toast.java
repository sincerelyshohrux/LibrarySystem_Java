package uz.inha.library.client.ui;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.UIManager;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/** Oynaning o'ng pastki burchagida chiqib, o'zi yo'qoladigan xabar. */
public class Toast extends JPanel {

    private static final int WIDTH = 340, HEIGHT = 64, GAP = 10, MARGIN = 20;
    private static final List<Toast> visible = new ArrayList<>();

    private final Color color;
    private float alpha = 0f;

    private Toast(String icon, String title, String text, Color color) {
        super(new BorderLayout(12, 0));
        this.color = color;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 14));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(iconLabel.getFont().deriveFont(22f));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 14f));
        JLabel textLabel = Theme.muted(text);
        textLabel.setFont(textLabel.getFont().deriveFont(13f));

        JPanel texts = new JPanel(new BorderLayout());
        texts.setOpaque(false);
        texts.add(titleLabel, BorderLayout.NORTH);
        texts.add(textLabel, BorderLayout.SOUTH);
        add(iconLabel, BorderLayout.WEST);
        add(texts, BorderLayout.CENTER);
    }

    /** Xabarni ko'rsatadi: 0.3 s paydo bo'ladi, ~3.5 s turadi, keyin so'nadi. */
    public static void show(JFrame frame, String icon, String title, String text, Color color) {
        JLayeredPane layer = frame.getLayeredPane();
        Toast t = new Toast(icon, title, text, color);
        t.setSize(new Dimension(WIDTH, HEIGHT));
        layer.add(t, JLayeredPane.POPUP_LAYER);
        visible.add(0, t);
        layout(layer);

        final int[] tick = {0};
        Timer timer = new Timer(30, null);
        timer.addActionListener(e -> {
            tick[0]++;
            if (tick[0] <= 10) t.alpha = tick[0] / 10f;              // paydo bo'lish
            else if (tick[0] > 125) t.alpha = Math.max(0f, t.alpha - 0.1f); // so'nish
            if (t.alpha <= 0f && tick[0] > 125) {
                timer.stop();
                visible.remove(t);
                layer.remove(t);
                layout(layer);
            }
            t.repaint();
        });
        timer.start();
    }

    /** Xabarlarni pastdan yuqoriga taxlaydi (eng yangisi pastda). */
    private static void layout(JComponent layer) {
        int y = layer.getHeight() - MARGIN;
        for (Toast t : visible) {
            if (t.getParent() != layer) continue;
            y -= HEIGHT;
            t.setLocation(layer.getWidth() - WIDTH - MARGIN, y);
            y -= GAP;
        }
        layer.repaint();
    }

    @Override
    protected void paintChildren(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.SrcOver.derive(alpha));
        super.paintChildren(g2);
        g2.dispose();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setComposite(AlphaComposite.SrcOver.derive(alpha));
        int w = getWidth(), h = getHeight();
        // soya
        g2.setColor(new Color(0, 0, 0, 30));
        g2.fillRoundRect(2, 4, w - 4, h - 4, 16, 16);
        // fon
        g2.setColor(UIManager.getColor("Table.background"));
        g2.fillRoundRect(0, 0, w - 3, h - 5, 16, 16);
        g2.setColor(Theme.isDark() ? new Color(0x3A3F47) : new Color(0xE2E8F0));
        g2.drawRoundRect(0, 0, w - 3, h - 5, 16, 16);
        // chapdagi rangli chiziq
        g2.setColor(color);
        g2.fillRoundRect(6, 10, 4, h - 25, 4, 4);
        g2.dispose();
    }
}
