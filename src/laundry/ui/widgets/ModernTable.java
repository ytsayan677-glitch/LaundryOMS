package laundry.ui.widgets;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Clean, borderless table with pill badges and right aligned numbers. */
public class ModernTable extends JTable {
    private final Set<Integer> rightCols = new HashSet<>();

    public ModernTable(String... columns) {
        super(new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        setRowHeight(48);
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setFillsViewportHeight(true);
        setBackground(Color.WHITE);
        setForeground(Theme.TEXT);
        setFont(Theme.font(Font.PLAIN, 13.5f));
        setSelectionBackground(Theme.PRIMARY_SOFT);
        setSelectionForeground(Theme.TEXT);
        setFocusable(false);
        getTableHeader().setReorderingAllowed(false);
        getTableHeader().setPreferredSize(new Dimension(100, 42));
        getTableHeader().setDefaultRenderer(new HeaderRenderer());
        setDefaultRenderer(Object.class, new CellRenderer());
        setDefaultRenderer(Number.class, new CellRenderer());
        setDefaultRenderer(Badge.class, new BadgeRenderer());
    }

    public DefaultTableModel model() {
        return (DefaultTableModel) getModel();
    }

    public void rightAlign(int... cols) {
        for (int c : cols) rightCols.add(c);
    }

    public void widths(int... w) {
        for (int i = 0; i < w.length && i < getColumnCount(); i++) {
            getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        }
    }

    public void setRows(List<Object[]> rows) {
        DefaultTableModel m = model();
        m.setRowCount(0);
        for (Object[] r : rows) m.addRow(r);
    }

    public JScrollPane scroll() {
        JScrollPane sp = new JScrollPane(this);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
        sp.getVerticalScrollBar().setUnitIncrement(18);
        return sp;
    }

    @Override
    public Class<?> getColumnClass(int c) {
        if (getRowCount() > 0 && getValueAt(0, c) != null) return getValueAt(0, c).getClass();
        return Object.class;
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v == null ? "" : v.toString().toUpperCase(), false, false, r, c);
            l.setFont(Theme.font(Font.BOLD, 11.5f));
            l.setForeground(Theme.MUTED);
            l.setBackground(new Color(0xF8FAFC));
            l.setOpaque(true);
            l.setBorder(BorderFactory.createCompoundBorder(new MatteBorder(0, 0, 1, 0, Theme.BORDER), new EmptyBorder(0, 16, 0, 16)));
            l.setHorizontalAlignment(((ModernTable) t).rightCols.contains(c) ? SwingConstants.RIGHT : SwingConstants.LEFT);
            return l;
        }
    }

    private static class CellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, false, r, c);
            l.setBorder(BorderFactory.createCompoundBorder(new MatteBorder(0, 0, 1, 0, new Color(0xF1F5F9)), new EmptyBorder(0, 16, 0, 16)));
            l.setHorizontalAlignment(((ModernTable) t).rightCols.contains(c) ? SwingConstants.RIGHT : SwingConstants.LEFT);
            l.setBackground(sel ? Theme.PRIMARY_SOFT : Color.WHITE);
            l.setForeground(Theme.TEXT);
            return l;
        }
    }

    private static class BadgeRenderer implements TableCellRenderer {
        private Badge badge;
        private boolean selected;
        private final JComponent comp = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.hints(g.create());
                g2.setColor(selected ? Theme.PRIMARY_SOFT : Color.WHITE);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(0xF1F5F9));
                g2.fillRect(0, getHeight() - 1, getWidth(), 1);
                if (badge != null) {
                    g2.setFont(Theme.font(Font.BOLD, 12f));
                    FontMetrics fm = g2.getFontMetrics();
                    int tw = fm.stringWidth(badge.text());
                    int pw = tw + 32, ph = 26;
                    int x = 16, y = (getHeight() - ph) / 2;
                    g2.setColor(Theme.alpha(badge.color(), 28));
                    g2.fill(new RoundRectangle2D.Double(x, y, pw, ph, ph, ph));
                    g2.setColor(badge.color());
                    g2.fillOval(x + 10, y + ph / 2 - 3, 6, 6);
                    g2.drawString(badge.text(), x + 21, y + (ph + fm.getAscent() - fm.getDescent()) / 2);
                }
                g2.dispose();
            }
        };

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
            badge = v instanceof Badge ? (Badge) v : null;
            selected = sel;
            return comp;
        }
    }
}
