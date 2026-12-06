package laundry.ui.widgets;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Standalone status pill (same look as the table badges). */
public class Pill extends JComponent {
    private final String text;
    private final Color color;

    public Pill(String text, Color color) {
        this.text = text;
        this.color = color;
        setOpaque(false);
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(Theme.font(Font.BOLD, 12.5f));
        return new Dimension(fm.stringWidth(text) + 40, 30);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.hints(g.create());
        g2.setColor(Theme.alpha(color, 30));
        g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
        g2.setColor(color);
        g2.fillOval(13, getHeight() / 2 - 3, 7, 7);
        g2.setFont(Theme.font(Font.BOLD, 12.5f));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, 26, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
        g2.dispose();
    }
}
