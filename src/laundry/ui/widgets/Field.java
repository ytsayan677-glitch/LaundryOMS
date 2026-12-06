package laundry.ui.widgets;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;

/** Rounded text field with placeholder text. */
public class Field extends JTextField {
    private final String placeholder;

    public Field(String placeholder) {
        this.placeholder = placeholder;
        setOpaque(false);
        setBorder(new EmptyBorder(10, 14, 10, 14));
        setFont(Theme.font(Font.PLAIN, 13.5f));
        setForeground(Theme.TEXT);
        setCaretColor(Theme.PRIMARY);
        setSelectionColor(Theme.alpha(Theme.PRIMARY, 70));
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { repaint(); }
            @Override public void focusLost(FocusEvent e) { repaint(); }
        });
    }

    /** Rounded background shared with {@link PassField} and {@link Combo}. */
    static void box(Graphics g, JComponent c, boolean focus) {
        Graphics2D g2 = Theme.hints(g.create());
        int w = c.getWidth(), h = c.getHeight();
        if (focus) {
            g2.setColor(Theme.alpha(Theme.PRIMARY, 40));
            g2.fill(new RoundRectangle2D.Double(0, 0, w, h, 14, 14));
        }
        g2.setColor(c.isEnabled() ? Color.WHITE : new Color(0xF1F5F9));
        g2.fill(new RoundRectangle2D.Double(1.5, 1.5, w - 3, h - 3, 11, 11));
        g2.setColor(focus ? Theme.PRIMARY : new Color(0xCBD5E1));
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(new RoundRectangle2D.Double(1.5, 1.5, w - 3, h - 3, 11, 11));
        g2.dispose();
    }

    @Override
    protected void paintComponent(Graphics g) {
        box(g, this, isFocusOwner());
        super.paintComponent(g);
        if (getText().isEmpty() && !placeholder.isEmpty()) {
            Graphics2D g2 = Theme.hints(g.create());
            g2.setColor(new Color(0x94A3B8));
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(placeholder, getInsets().left, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}
