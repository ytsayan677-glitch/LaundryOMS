package laundry.ui;

import laundry.exception.LaundryException;
import laundry.model.Staff;
import laundry.ui.widgets.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.*;

/** Split-screen sign-in window with an animated washing machine. */
public class LoginFrame extends JFrame {
    private final AppContext ctx;
    private final Field user = new Field("Username");
    private final PassField pass = new PassField("Password");
    private final JLabel error = Theme.label(" ", Font.PLAIN, 12.5f, Theme.DANGER);

    public LoginFrame(AppContext ctx) {
        super("FreshFold – Sign in");
        this.ctx = ctx;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1020, 660);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(new ArtPanel());
        root.add(buildForm());
        setContentPane(root);
        getRootPane().setDefaultButton(null);
    }

    private JPanel buildForm() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(0, 72, 0, 72));

        JLabel hello = Theme.label("Welcome back", Font.BOLD, 32, Theme.TEXT);
        JLabel sub = Theme.label("Sign in to manage orders, customers and billing.", Font.PLAIN, 14, Theme.MUTED);
        Btn go = new Btn("Sign in");
        go.setFont(Theme.font(Font.BOLD, 15f));
        go.addActionListener(e -> attempt());
        pass.addActionListener(e -> attempt());
        user.addActionListener(e -> pass.requestFocusInWindow());

        JPanel hint = new JPanel(new GridLayout(2, 1, 0, 2)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.hints(g.create());
                g2.setColor(Theme.PRIMARY_SOFT);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 14, 14));
                g2.dispose();
            }
        };
        hint.setOpaque(false);
        hint.setBorder(new EmptyBorder(12, 16, 12, 16));
        hint.add(Theme.label("Demo accounts", Font.BOLD, 12.5f, Theme.PRIMARY));
        hint.add(Theme.label("admin / admin123     staff / staff123", Font.PLAIN, 12.5f, Theme.MUTED));

        add(p, Box.createVerticalGlue());
        add(p, hello);
        add(p, Box.createVerticalStrut(6));
        add(p, sub);
        add(p, Box.createVerticalStrut(34));
        add(p, Theme.label("Username", Font.BOLD, 12.5f, Theme.TEXT));
        add(p, Box.createVerticalStrut(6));
        add(p, user);
        add(p, Box.createVerticalStrut(16));
        add(p, Theme.label("Password", Font.BOLD, 12.5f, Theme.TEXT));
        add(p, Box.createVerticalStrut(6));
        add(p, pass);
        add(p, Box.createVerticalStrut(8));
        add(p, error);
        add(p, Box.createVerticalStrut(14));
        add(p, go);
        add(p, Box.createVerticalStrut(26));
        add(p, hint);
        add(p, Box.createVerticalGlue());
        return p;
    }

    private static void add(JPanel p, Component c) {
        if (c instanceof JComponent) {
            JComponent j = (JComponent) c;
            j.setAlignmentX(Component.LEFT_ALIGNMENT);
            if (!(c instanceof Box.Filler)) {
                j.setMaximumSize(new Dimension(Integer.MAX_VALUE, j.getPreferredSize().height));
            }
        }
        p.add(c);
    }

    private void attempt() {
        try {
            Staff s = ctx.auth.login(user.getText(), new String(pass.getPassword()));
            ctx.currentUser = s;
            new MainFrame(ctx).setVisible(true);
            dispose();
        } catch (LaundryException ex) {
            error.setText(ex.getMessage());
            pass.setText("");
            pass.requestFocusInWindow();
        }
    }

    /** Gradient panel with an animated washing machine drawn in Java2D. */
    private static class ArtPanel extends JPanel {
        private final long t0 = System.nanoTime();
        private final Timer timer = new Timer(16, e -> repaint());

        ArtPanel() {
            setOpaque(true);
            timer.start();
        }

        @Override
        public void removeNotify() {
            timer.stop();
            super.removeNotify();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.hints(g.create());
            int w = getWidth(), h = getHeight();
            double t = (System.nanoTime() - t0) / 1e9;
            g2.setPaint(new GradientPaint(0, 0, new Color(0x4338CA), w, h, new Color(0x06B6D4)));
            g2.fillRect(0, 0, w, h);
            g2.setColor(new Color(255, 255, 255, 18));
            g2.fillOval(-90, -90, 320, 320);
            g2.fillOval(w - 220, h - 240, 400, 400);
            g2.setColor(new Color(255, 255, 255, 12));
            g2.fillOval(w - 150, 70, 170, 170);

            // brand
            g2.setColor(new Color(255, 255, 255, 40));
            g2.fill(new RoundRectangle2D.Double(40, 38, 46, 46, 16, 16));
            Icons.draw(g2, "wash", 51, 49, 24, Color.WHITE);
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.font(Font.BOLD, 24f));
            g2.drawString("FreshFold", 100, 70);

            // machine body
            int mw = 240, mh = 290, mx = (w - mw) / 2, my = (h - mh) / 2 - 12;
            g2.setColor(new Color(0, 0, 0, 40));
            g2.fill(new RoundRectangle2D.Double(mx + 8, my + 18, mw, mh, 42, 42));
            g2.setColor(new Color(255, 255, 255, 245));
            g2.fill(new RoundRectangle2D.Double(mx, my, mw, mh, 42, 42));
            g2.setColor(new Color(0xE2E8F0));
            g2.fillRect(mx + 20, my + 66, mw - 40, 2);
            g2.setColor(new Color(0xCBD5E1));
            g2.fill(new Ellipse2D.Double(mx + 24, my + 22, 28, 28));
            g2.setColor(Theme.PRIMARY);
            g2.fill(new Ellipse2D.Double(mx + 34, my + 28, 8, 8));
            g2.setColor(new Color(0xE2E8F0));
            g2.fill(new RoundRectangle2D.Double(mx + mw - 120, my + 26, 70, 20, 10, 10));
            boolean blink = ((int) (t * 2)) % 2 == 0;
            g2.setColor(blink ? Theme.SUCCESS : new Color(0x86EFAC));
            g2.fill(new Ellipse2D.Double(mx + mw - 44, my + 30, 12, 12));

            // door
            int cx = mx + mw / 2, cy = my + mh / 2 + 34, r = 84;
            g2.setColor(new Color(0xE2E8F0));
            g2.fill(new Ellipse2D.Double(cx - r - 10, cy - r - 10, 2 * r + 20, 2 * r + 20));
            g2.setColor(new Color(0xCBD5E1));
            g2.fill(new Ellipse2D.Double(cx - r - 4, cy - r - 4, 2 * r + 8, 2 * r + 8));
            Shape drum = new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r);
            Shape oldClip = g2.getClip();
            g2.setClip(drum);
            g2.setPaint(new GradientPaint(cx, cy - r, new Color(0x1E293B), cx, cy + r, new Color(0x0F172A)));
            g2.fillRect(cx - r, cy - r, 2 * r, 2 * r);
            // water
            Path2D water = new Path2D.Double();
            water.moveTo(cx - r, cy + r);
            for (int x = cx - r; x <= cx + r; x += 4) {
                water.lineTo(x, cy + 8 + Math.sin(x * 0.06 + t * 3.2) * 6);
            }
            water.lineTo(cx + r, cy + r);
            water.closePath();
            g2.setPaint(new GradientPaint(cx, cy, new Color(34, 211, 238, 200), cx, cy + r, new Color(79, 70, 229, 220)));
            g2.fill(water);
            // clothes
            Color[] cols = {new Color(0xA5B4FC), new Color(0xF9A8D4), new Color(0xFDE68A)};
            for (int i = 0; i < 3; i++) {
                double a = t * 2.4 + i * 2.094;
                double px = cx + Math.cos(a) * 36, py = cy + 8 + Math.sin(a) * 36;
                AffineTransform old = g2.getTransform();
                g2.rotate(a * 1.6, px, py);
                g2.setColor(cols[i]);
                g2.fill(new RoundRectangle2D.Double(px - 17, py - 11, 34, 22, 10, 10));
                g2.setTransform(old);
            }
            // bubbles
            g2.setColor(new Color(255, 255, 255, 120));
            for (int i = 0; i < 14; i++) {
                double ph = (t * 0.22 + i * 0.173) % 1.0;
                double bx = cx + Math.sin(i * 1.9 + t * 0.8) * r * 0.62;
                double by = cy + r - ph * 2 * r;
                double br = 3 + (i % 4) * 2;
                g2.draw(new Ellipse2D.Double(bx - br, by - br, 2 * br, 2 * br));
            }
            g2.setClip(oldClip);
            // glass highlight
            g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(255, 255, 255, 90));
            g2.draw(new Arc2D.Double(cx - r + 14, cy - r + 14, 2 * r - 28, 2 * r - 28, 110, 55, Arc2D.OPEN));

            // headline
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.font(Font.BOLD, 28f));
            String head = "Laundry made effortless.";
            g2.drawString(head, (w - g2.getFontMetrics().stringWidth(head)) / 2, my + mh + 58);
            g2.setColor(new Color(255, 255, 255, 200));
            g2.setFont(Theme.font(Font.PLAIN, 14.5f));
            String sub = "Orders, customers and billing – all in one place.";
            g2.drawString(sub, (w - g2.getFontMetrics().stringWidth(sub)) / 2, my + mh + 86);
            g2.dispose();
        }
    }
}
