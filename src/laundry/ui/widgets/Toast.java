package laundry.ui.widgets;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Small auto-closing notification shown at the bottom-right of the application window. */
public final class Toast {
    private Toast() {
    }

    public static void success(Component anchor, String msg) { show(anchor, msg, Theme.SUCCESS, "check"); }

    public static void error(Component anchor, String msg) { show(anchor, msg, Theme.DANGER, "alert"); }

    private static void show(Component anchor, String msg, Color color, String icon) {
        Window owner = anchor == null ? null : (anchor instanceof Window ? (Window) anchor : SwingUtilities.getWindowAncestor(anchor));
        if (owner == null || !owner.isShowing()) return;
        JWindow w = new JWindow(owner);
        JComponent body = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.hints(g.create());
                g2.setColor(Theme.SIDEBAR);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 16, 16));
                g2.setColor(color);
                g2.fill(new RoundRectangle2D.Double(12, 12, 28, 28, 10, 10));
                Icons.draw(g2, icon, 18, 18, 16, Color.WHITE);
                g2.setColor(Color.WHITE);
                g2.setFont(Theme.font(Font.BOLD, 13.5f));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(msg, 54, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }

            @Override
            public Dimension getPreferredSize() {
                FontMetrics fm = getFontMetrics(Theme.font(Font.BOLD, 13.5f));
                return new Dimension(fm.stringWidth(msg) + 80, 52);
            }
        };
        try {
            w.setBackground(new Color(0, 0, 0, 0));
        } catch (UnsupportedOperationException ignored) {
            // translucent windows not supported - the toast simply gets square corners
        }
        w.setContentPane(body);
        w.pack();
        Point p = owner.getLocationOnScreen();
        w.setLocation(p.x + owner.getWidth() - w.getWidth() - 28, p.y + owner.getHeight() - w.getHeight() - 36);
        w.setAlwaysOnTop(true);
        w.setVisible(true);
        Timer hide = new Timer(2600, e -> w.dispose());
        hide.setRepeats(false);
        hide.start();
    }
}
