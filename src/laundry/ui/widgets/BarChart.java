package laundry.ui.widgets;

import laundry.util.Money;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/** Animated vertical bar chart with hover highlight. */
public class BarChart extends JComponent {
    private List<String> labels = List.of();
    private double[] values = new double[0];
    private float progress = 1f;
    private int hover = -1;
    private Timer timer;

    public BarChart() {
        setOpaque(false);
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int i = indexAt(e.getX());
                if (i != hover) { hover = i; repaint(); }
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mouseExited(MouseEvent e) { hover = -1; repaint(); }
        });
    }

    public void setData(List<String> labels, double[] values) {
        this.labels = labels;
        this.values = values;
        progress = 0;
        if (timer != null) timer.stop();
        timer = new Timer(14, e -> {
            progress += 0.06f;
            if (progress >= 1f) { progress = 1f; timer.stop(); }
            repaint();
        });
        timer.start();
    }

    private int indexAt(int x) {
        if (values.length == 0) return -1;
        int left = 54, right = 8;
        double slot = (getWidth() - left - right) / (double) values.length;
        int i = (int) Math.floor((x - left) / slot);
        return i >= 0 && i < values.length ? i : -1;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.hints(g.create());
        int left = 54, right = 8, top = 22, bottom = 30;
        int w = getWidth() - left - right, h = getHeight() - top - bottom;
        double max = 0;
        for (double v : values) max = Math.max(max, v);
        double step = niceStep(max <= 0 ? 100 : max / 4);
        double ceiling = step * Math.max(1, Math.ceil(max / step));
        g2.setFont(Theme.font(Font.PLAIN, 11.5f));
        FontMetrics fm = g2.getFontMetrics();
        for (double v = 0; v <= ceiling + 0.001; v += step) {
            int y = top + h - (int) (h * v / ceiling);
            g2.setColor(new Color(0xEEF1F6));
            g2.drawLine(left, y, left + w, y);
            g2.setColor(Theme.MUTED);
            String s = Money.compact(v);
            g2.drawString(s, left - 10 - fm.stringWidth(s), y + 4);
        }
        if (values.length == 0) { g2.dispose(); return; }
        double slot = w / (double) values.length;
        double bw = Math.min(46, slot * 0.5);
        double ease = 1 - Math.pow(1 - progress, 3);
        for (int i = 0; i < values.length; i++) {
            double bh = h * (values[i] / ceiling) * ease;
            double x = left + slot * i + (slot - bw) / 2;
            double y = top + h - bh;
            if (bh > 0.5) {
                boolean hv = i == hover;
                g2.setPaint(new GradientPaint(0, (float) y, hv ? Theme.ACCENT : Theme.PRIMARY, 0, (float) (y + bh), hv ? Theme.PRIMARY : Theme.ACCENT));
                g2.fill(new RoundRectangle2D.Double(x, y, bw, Math.max(bh, 8), 10, 10));
            }
            if (i == hover || (values[i] > 0 && values.length <= 8)) {
                g2.setColor(i == hover ? Theme.TEXT : Theme.MUTED);
                g2.setFont(Theme.font(i == hover ? Font.BOLD : Font.PLAIN, 11.5f));
                String s = Money.compact(values[i]);
                g2.drawString(s, (float) (x + (bw - g2.getFontMetrics().stringWidth(s)) / 2), (float) (y - 6));
            }
            g2.setFont(Theme.font(Font.PLAIN, 12f));
            g2.setColor(i == hover ? Theme.TEXT : Theme.MUTED);
            String lbl = labels.get(i);
            g2.drawString(lbl, (float) (left + slot * i + (slot - g2.getFontMetrics().stringWidth(lbl)) / 2), getHeight() - 8);
        }
        g2.dispose();
    }

    private static double niceStep(double raw) {
        double mag = Math.pow(10, Math.floor(Math.log10(raw)));
        double n = raw / mag;
        double f = n <= 1 ? 1 : n <= 2 ? 2 : n <= 5 ? 5 : 10;
        return f * mag;
    }
}
