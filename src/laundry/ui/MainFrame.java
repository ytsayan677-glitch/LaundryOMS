package laundry.ui;

import laundry.ui.panels.*;
import laundry.ui.widgets.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/** Main application window: dark sidebar + switchable pages. */
public class MainFrame extends JFrame implements Navigator {
    private final AppContext ctx;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, Page> pages = new LinkedHashMap<>();
    private final Map<String, NavItem> navItems = new LinkedHashMap<>();
    private final JLabel title = Theme.label("", Font.BOLD, 26, Theme.TEXT);
    private final JLabel subtitle = Theme.label("", Font.PLAIN, 13.5f, Theme.MUTED);

    public MainFrame(AppContext ctx) {
        super("FreshFold – Laundry Service Order Management");
        this.ctx = ctx;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1360, 820);
        setMinimumSize(new Dimension(1180, 700));
        setLocationRelativeTo(null);

        pages.put("dashboard", new DashboardPanel(ctx, this));
        pages.put("new", new NewOrderPanel(ctx, this));
        pages.put("orders", new OrdersPanel(ctx, this));
        pages.put("customers", new CustomersPanel(ctx, this));
        pages.put("prices", new PriceListPanel(ctx, this));
        for (Map.Entry<String, Page> e : pages.entrySet()) content.add(e.getValue(), e.getKey());
        content.setOpaque(false);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Theme.BG);
        main.add(buildHeader(), BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(main, BorderLayout.CENTER);
        setContentPane(root);
        go("dashboard");
    }

    // ---- navigation ----------------------------------------------------------------------

    @Override
    public void go(String key) {
        Page p = pages.get(key);
        if (p == null) return;
        navItems.forEach((k, n) -> n.setSelected(k.equals(key)));
        title.setText(p.title());
        subtitle.setText(p.subtitle());
        p.onShow();
        cards.show(content, key);
    }

    @Override
    public void openOrder(String orderId) {
        go("orders");
        ((OrdersPanel) pages.get("orders")).open(orderId);
    }

    // ---- layout --------------------------------------------------------------------------

    private JComponent buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setOpaque(false);
        h.setBorder(new EmptyBorder(22, 30, 14, 30));
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(title);
        left.add(Box.createVerticalStrut(2));
        left.add(subtitle);
        h.add(left, BorderLayout.WEST);

        JLabel date = Theme.label(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")),
                Font.PLAIN, 13, Theme.MUTED);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);
        right.add(date);
        h.add(right, BorderLayout.EAST);
        return h;
    }

    private JComponent buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(Theme.SIDEBAR);
        side.setPreferredSize(new Dimension(252, 0));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(24, 16, 18, 16));

        side.add(new Brand());
        side.add(Box.createVerticalStrut(30));
        JLabel menu = Theme.label("MENU", Font.BOLD, 11, new Color(0x64748B));
        menu.setBorder(new EmptyBorder(0, 14, 8, 0));
        menu.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(menu);

        addNav(side, "dashboard", "dashboard", "Dashboard");
        addNav(side, "new", "plus", "New Order");
        addNav(side, "orders", "orders", "Orders");
        addNav(side, "customers", "users", "Customers");
        addNav(side, "prices", "tag", "Price List");

        side.add(Box.createVerticalGlue());
        side.add(new UserCard());
        side.add(Box.createVerticalStrut(10));
        NavItem out = new NavItem("logout", "Sign out");
        out.setAlignmentX(Component.LEFT_ALIGNMENT);
        out.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        out.onClick(() -> {
            ctx.currentUser = null;
            new LoginFrame(ctx).setVisible(true);
            dispose();
        });
        side.add(out);
        return side;
    }

    private void addNav(JPanel side, String key, String icon, String label) {
        NavItem n = new NavItem(icon, label);
        n.setAlignmentX(Component.LEFT_ALIGNMENT);
        n.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        n.onClick(() -> go(key));
        navItems.put(key, n);
        side.add(n);
        side.add(Box.createVerticalStrut(4));
    }

    // ---- sidebar pieces ------------------------------------------------------------------

    private static class Brand extends JComponent {
        Brand() {
            setPreferredSize(new Dimension(220, 48));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.hints(g.create());
            g2.setPaint(new GradientPaint(0, 0, Theme.PRIMARY, 44, 44, Theme.ACCENT));
            g2.fill(new RoundRectangle2D.Double(0, 2, 44, 44, 14, 14));
            Icons.draw(g2, "wash", 10, 12, 24, Color.WHITE);
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.font(Font.BOLD, 19f));
            g2.drawString("FreshFold", 56, 22);
            g2.setColor(new Color(0x94A3B8));
            g2.setFont(Theme.font(Font.PLAIN, 12f));
            g2.drawString("Laundry Manager", 56, 40);
            g2.dispose();
        }
    }

    private class UserCard extends JComponent {
        UserCard() {
            setPreferredSize(new Dimension(220, 62));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.hints(g.create());
            g2.setColor(Theme.SIDEBAR_ALT);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 16, 16));
            g2.setPaint(new GradientPaint(0, 0, Theme.PRIMARY, 40, 40, Theme.ACCENT));
            g2.fill(new Ellipse2D.Double(12, 11, 40, 40));
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.font(Font.BOLD, 14f));
            String ini = ctx.currentUser == null ? "?" : ctx.currentUser.getInitials();
            g2.drawString(ini, 32 - g2.getFontMetrics().stringWidth(ini) / 2, 36);
            g2.setFont(Theme.font(Font.BOLD, 13.5f));
            String name = ctx.currentUser == null ? "" : ctx.currentUser.getName();
            g2.drawString(name, 64, 28);
            g2.setColor(new Color(0x94A3B8));
            g2.setFont(Theme.font(Font.PLAIN, 12f));
            g2.drawString(ctx.currentUser == null ? "" : ctx.currentUser.getRole(), 64, 45);
            g2.dispose();
        }
    }

    private static class NavItem extends JComponent {
        private final String icon, label;
        private boolean selected, hover;
        private Runnable click = () -> { };

        NavItem(String icon, String label) {
            this.icon = icon;
            this.label = label;
            setPreferredSize(new Dimension(220, 46));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) { click.run(); }
            });
        }

        void onClick(Runnable r) { click = r; }

        void setSelected(boolean s) { selected = s; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.hints(g.create());
            if (selected) {
                g2.setPaint(new GradientPaint(0, 0, Theme.PRIMARY, getWidth(), 0, new Color(0x6366F1)));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 14, 14));
            } else if (hover) {
                g2.setColor(Theme.SIDEBAR_ALT);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 14, 14));
            }
            Color c = selected ? Color.WHITE : hover ? Color.WHITE : new Color(0x94A3B8);
            Icons.draw(g2, icon, 16, (getHeight() - 22) / 2.0, 22, c);
            g2.setColor(c);
            g2.setFont(Theme.font(selected ? Font.BOLD : Font.PLAIN, 14f));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, 50, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}
