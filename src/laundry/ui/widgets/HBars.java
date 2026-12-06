package laundry.ui.widgets;

import laundry.util.Money;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/** Animated list of horizontal progress bars (one value per category). */
public class HBars extends JComponent {
    private record Row(String label, double value, Color color) {
    }

    private final List<Row> rows = new ArrayList<>();
    private float progress = 1f;
    private Timer timer;

    public HBars() {
        setOpaque(false);
    }

    public void clear() { rows.clear(); }

    public void add(String label, double value, Color color) { rows.add(new Row(label, value, color)); }

    public void play() {
        progress = 0;
        if (timer != null) timer.stop();
        timer = new Timer(14, e -> {
            progress += 0.05f;
            if (progress >= 1f) { progress = 1f; timer.stop(); }
            repaint();
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.hints(g.create());
        double max = 1;
        for (Row r : rows) max = Math.max(max, r.value);
        int rowH = Math.max(46, getHeight() / Math.max(1, rows.size()));
        int y = 4;
        double ease = 1 - Math.pow(1 - progress, 3);
        for (Row r : rows) {
            g2.setFont(Theme.font(Font.PLAIN, 13f));
            g2.setColor(Theme.TEXT);
            g2.drawString(r.label, 0, y + 14);
            g2.setFont(Theme.font(Font.BOLD, 13f));
            String v = Money.whole(r.value);
            g2.drawString(v, getWidth() - g2.getFontMetrics().stringWidth(v), y + 14);
            g2.setColor(new Color(0xF1F5F9));
            g2.fill(new RoundRectangle2D.Double(0, y + 22, getWidth(), 9, 9, 9));
            g2.setColor(r.color);
            g2.fill(new RoundRectangle2D.Double(0, y + 22, Math.max(9, getWidth() * (r.value / max) * ease), 9, 9, 9));
            y += rowH;
        }
        g2.dispose();
    }
}
