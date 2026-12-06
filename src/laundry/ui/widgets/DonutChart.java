package laundry.ui.widgets;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.util.ArrayList;
import java.util.List;

/** Animated donut chart with a legend. */
public class DonutChart extends JComponent {
    private record Slice(String label, double value, Color color) {
    }

    private final List<Slice> slices = new ArrayList<>();
    private float progress = 1f;
    private Timer timer;

    public DonutChart() {
        setOpaque(false);
    }

    public void clear() { slices.clear(); }

    public void add(String label, double value, Color color) { slices.add(new Slice(label, value, color)); }

    public void play() {
        progress = 0;
        if (timer != null) timer.stop();
        timer = new Timer(14, e -> {
            progress += 0.045f;
            if (progress >= 1f) { progress = 1f; timer.stop(); }
            repaint();
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.hints(g.create());
        double total = 0;
        for (Slice s : slices) total += s.value;
        int size = Math.max(90, Math.min(getHeight() - 8, getWidth() / 2));
        int thick = Math.max(16, size / 6);
        int x = 8, y = (getHeight() - size) / 2;
        double ease = 1 - Math.pow(1 - progress, 3);
        Arc2D.Double ring = new Arc2D.Double(x + thick / 2.0, y + thick / 2.0, size - thick, size - thick, 0, 360, Arc2D.OPEN);
        g2.setStroke(new BasicStroke(thick, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(0xF1F5F9));
        g2.draw(ring);
        if (total > 0) {
            double start = 90;
            for (Slice s : slices) {
                if (s.value <= 0) continue;
                double sweep = -360.0 * s.value / total * ease;
                g2.setColor(s.color);
                g2.draw(new Arc2D.Double(x + thick / 2.0, y + thick / 2.0, size - thick, size - thick, start, sweep, Arc2D.OPEN));
                start += sweep;
            }
        }
        g2.setColor(Theme.TEXT);
        g2.setFont(Theme.font(Font.BOLD, size / 4.2f));
        String t = String.valueOf((int) total);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(t, x + (size - fm.stringWidth(t)) / 2f, y + size / 2f + 2);
        g2.setColor(Theme.MUTED);
        g2.setFont(Theme.font(Font.PLAIN, 12f));
        fm = g2.getFontMetrics();
        String sub = "Orders";
        g2.drawString(sub, x + (size - fm.stringWidth(sub)) / 2f, y + size / 2f + 20);

        int lx = x + size + 28;
        int ly = y + Math.max(0, (size - slices.size() * 30) / 2);
        for (Slice s : slices) {
            g2.setColor(s.color);
            g2.fillRoundRect(lx, ly + 6, 12, 12, 5, 5);
            g2.setColor(Theme.TEXT);
            g2.setFont(Theme.font(Font.PLAIN, 13f));
            g2.drawString(s.label, lx + 22, ly + 17);
            g2.setFont(Theme.font(Font.BOLD, 13f));
            g2.setColor(Theme.MUTED);
            String v = String.valueOf((int) s.value);
            g2.drawString(v, getWidth() - 8 - g2.getFontMetrics().stringWidth(v), ly + 17);
            ly += 30;
        }
        g2.dispose();
    }
}
