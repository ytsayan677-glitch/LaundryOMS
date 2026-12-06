package laundry.ui.widgets;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** White rounded panel with a soft drop shadow. */
public class Card extends JPanel {
    private static final int SHADOW = 6;
    private Color fill = Color.WHITE;
    private int arc = 18;

    public Card(LayoutManager lm, int pad) {
        super(lm);
        setOpaque(false);
        setBorder(new EmptyBorder(pad + SHADOW, pad + SHADOW, pad + SHADOW + 1, pad + SHADOW));
    }

    public Card(int pad) {
        this(new BorderLayout(), pad);
    }

    public Card fill(Color c) {
        this.fill = c;
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.hints(g.create());
        int w = getWidth(), h = getHeight();
        for (int i = SHADOW; i >= 1; i--) {
            int a = (int) (2 + (SHADOW - i) * 1.6);
            g2.setColor(new Color(15, 23, 42, a));
            g2.fill(new RoundRectangle2D.Double(SHADOW - i, SHADOW - i + 2, w - 2 * (SHADOW - i), h - 2 * (SHADOW - i) - 2, arc + i, arc + i));
        }
        g2.setColor(fill);
        g2.fill(new RoundRectangle2D.Double(SHADOW, SHADOW - 1, w - 2 * SHADOW, h - 2 * SHADOW, arc, arc));
        g2.setColor(new Color(226, 232, 240, 140));
        g2.draw(new RoundRectangle2D.Double(SHADOW + .5, SHADOW - .5, w - 2 * SHADOW - 1, h - 2 * SHADOW - 1, arc, arc));
        g2.dispose();
        super.paintComponent(g);
    }
}
