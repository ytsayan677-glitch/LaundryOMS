package laundry.ui.widgets;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/** Flat, rounded button with hover and pressed states. */
public class Btn extends JButton {
    public enum Kind { PRIMARY, SECONDARY, DANGER, SUCCESS, GHOST }

    private final Kind kind;
    private boolean hover, press;

    public Btn(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(Theme.font(Font.BOLD, 13f));
        setBorder(new EmptyBorder(10, 20, 10, 20));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; press = false; repaint(); }
            @Override public void mousePressed(MouseEvent e) { press = true; repaint(); }
            @Override public void mouseReleased(MouseEvent e) { press = false; repaint(); }
        });
    }

    public Btn(String text) {
        this(text, Kind.PRIMARY);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.hints(g.create());
        int w = getWidth(), h = getHeight();
        Color bg;
        switch (kind) {
            case DANGER: bg = hover ? new Color(0xDC2626) : Theme.DANGER; break;
            case SUCCESS: bg = hover ? new Color(0x059669) : Theme.SUCCESS; break;
            case SECONDARY: bg = hover ? new Color(0xF1F5F9) : Color.WHITE; break;
            case GHOST: bg = hover ? new Color(0xEEF2F6) : new Color(0, 0, 0, 0); break;
            default: bg = hover ? Theme.PRIMARY_DARK : Theme.PRIMARY;
        }
        if (!isEnabled()) bg = new Color(0xE2E8F0);
        if (press) bg = bg.darker();
        boolean solid = kind == Kind.PRIMARY || kind == Kind.SUCCESS || kind == Kind.DANGER;
        if (isEnabled() && hover && solid) {
            g2.setColor(Theme.alpha(bg, 60));
            g2.fill(new RoundRectangle2D.Double(0, 3, w, h - 1, 14, 14));
        }
        g2.setColor(bg);
        g2.fill(new RoundRectangle2D.Double(0, 0, w, h - 2, 12, 12));
        if (kind == Kind.SECONDARY) {
            g2.setColor(Theme.BORDER);
            g2.draw(new RoundRectangle2D.Double(.5, .5, w - 1, h - 3, 12, 12));
        }
        g2.dispose();
        setForeground(!isEnabled() ? Theme.MUTED : solid ? Color.WHITE : Theme.TEXT);
        super.paintComponent(g);
    }
}
