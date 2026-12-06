package laundry.ui.widgets;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/** Rounded password field with placeholder. */
public class PassField extends JPasswordField {
    private final String placeholder;

    public PassField(String placeholder) {
        this.placeholder = placeholder;
        setOpaque(false);
        setBorder(new EmptyBorder(10, 14, 10, 14));
        setFont(Theme.font(Font.PLAIN, 13.5f));
        setForeground(Theme.TEXT);
        setCaretColor(Theme.PRIMARY);
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { repaint(); }
            @Override public void focusLost(FocusEvent e) { repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Field.box(g, this, isFocusOwner());
        super.paintComponent(g);
        if (getPassword().length == 0) {
            Graphics2D g2 = Theme.hints(g.create());
            g2.setColor(new Color(0x94A3B8));
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(placeholder, getInsets().left, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}
