package laundry.ui.widgets;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.*;

/** Rounded combo box with a chevron arrow. */
public class Combo<E> extends JComboBox<E> {
    public Combo() {
        setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton b = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = Theme.hints(g.create());
                        g2.setColor(Theme.MUTED);
                        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        int cx = getWidth() / 2, cy = getHeight() / 2;
                        g2.drawPolyline(new int[]{cx - 4, cx, cx + 4}, new int[]{cy - 2, cy + 2, cy - 2}, 3);
                        g2.dispose();
                    }
                };
                b.setBorder(new EmptyBorder(0, 0, 0, 6));
                b.setContentAreaFilled(false);
                b.setFocusable(false);
                b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                b.setPreferredSize(new Dimension(30, 20));
                return b;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                // background is painted by the component itself
            }

            @Override
            protected ComboPopup createPopup() {
                return new BasicComboPopup(comboBox) {
                    @Override
                    protected void configurePopup() {
                        super.configurePopup();
                        setBorder(new LineBorder(Theme.BORDER));
                    }
                };
            }
        });
        setOpaque(false);
        setBorder(new EmptyBorder(6, 8, 6, 2));
        setFont(Theme.font(Font.PLAIN, 13.5f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel, boolean focus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, sel, false);
                l.setBorder(new EmptyBorder(8, 12, 8, 12));
                l.setFont(Theme.font(Font.PLAIN, 13.5f));
                if (index < 0) {
                    l.setOpaque(false);
                    l.setForeground(Theme.TEXT);
                } else {
                    l.setOpaque(true);
                    l.setBackground(sel ? Theme.PRIMARY_SOFT : Color.WHITE);
                    l.setForeground(sel ? Theme.PRIMARY : Theme.TEXT);
                }
                return l;
            }
        });
    }

    @SafeVarargs
    public Combo(E... items) {
        this();
        for (E e : items) addItem(e);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Field.box(g, this, isPopupVisible());
        super.paintComponent(g);
    }
}
