package laundry.ui.panels;

import laundry.model.Customer;
import laundry.model.Order;
import laundry.model.OrderStatus;
import laundry.model.ServiceType;
import laundry.service.OrderService;
import laundry.ui.AppContext;
import laundry.ui.Navigator;
import laundry.ui.Page;
import laundry.ui.widgets.*;
import laundry.util.Money;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DashboardPanel extends Page {
    private final StatCard total = new StatCard("box", Theme.PRIMARY, "Total orders");
    private final StatCard active = new StatCard("clock", Theme.WARN, "Active orders");
    private final StatCard collected = new StatCard("rupee", Theme.SUCCESS, "Revenue collected");
    private final StatCard pending = new StatCard("alert", Theme.DANGER, "Outstanding balance");
    private final BarChart bars = new BarChart();
    private final DonutChart donut = new DonutChart();
    private final HBars services = new HBars();
    private final ModernTable recent = new ModernTable("Order", "Customer", "Items", "Status", "Total");
    private final List<String> recentIds = new ArrayList<>();
    private final JLabel greeting = Theme.label("", Font.BOLD, 14, Theme.TEXT);

    public DashboardPanel(AppContext ctx, Navigator nav) {
        super(ctx, nav);
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(0, 0, 0, 0);

        JPanel stats = new JPanel(new GridLayout(1, 4, 0, 0));
        stats.setOpaque(false);
        stats.add(total);
        stats.add(active);
        stats.add(collected);
        stats.add(pending);
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; c.weightx = 1; c.weighty = 0;
        body.add(stats, c);

        c.gridy = 1; c.gridwidth = 1; c.weighty = 0.52;
        c.gridx = 0; c.weightx = 0.62;
        body.add(chartCard("Revenue – last 7 days", "Order value by day placed (incl. GST)", bars), c);
        c.gridx = 1; c.weightx = 0.38;
        body.add(chartCard("Orders by status", "Where every order is right now", donut), c);

        c.gridy = 2; c.weighty = 0.48;
        c.gridx = 0; c.weightx = 0.62;
        body.add(recentCard(), c);
        c.gridx = 1; c.weightx = 0.38;
        body.add(chartCard("Revenue by service", "Which services earn the most", services), c);

        recent.widths(90, 150, 80, 120, 90);
        recent.rightAlign(2, 4);
        recent.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int r = recent.getSelectedRow();
                if (e.getClickCount() == 2 && r >= 0 && r < recentIds.size()) nav.openOrder(recentIds.get(r));
            }
        });

        add(body, BorderLayout.CENTER);
    }

    @Override public String title() { return "Dashboard"; }

    @Override
    public String subtitle() {
        int h = LocalTime.now().getHour();
        String g = h < 12 ? "Good morning" : h < 17 ? "Good afternoon" : "Good evening";
        String name = ctx.currentUser == null ? "" : ctx.currentUser.getName().split(" ")[0];
        return g + ", " + name + " – here is how the shop is doing today.";
    }

    @Override
    public void onShow() {
        OrderService.Summary s = ctx.orders.summary();
        total.set(String.valueOf(s.totalOrders()), "all time");
        active.set(String.valueOf(s.activeOrders()), s.dueSoon() + " due today or overdue");
        collected.set(Money.whole(s.collected()), "payments received");
        pending.set(Money.whole(s.outstanding()), "yet to be collected");

        List<String> labels = new ArrayList<>();
        List<Double> vals = new ArrayList<>();
        DateTimeFormatter f = DateTimeFormatter.ofPattern("EEE d");
        for (Map.Entry<LocalDate, Double> e : ctx.orders.revenueByDay(7).entrySet()) {
            labels.add(e.getKey().format(f));
            vals.add(e.getValue());
        }
        bars.setData(labels, vals.stream().mapToDouble(Double::doubleValue).toArray());

        donut.clear();
        for (Map.Entry<OrderStatus, Integer> e : ctx.orders.countByStatus().entrySet()) {
            donut.add(e.getKey().getLabel(), e.getValue(), Theme.statusColor(e.getKey()));
        }
        donut.play();

        services.clear();
        Color[] cols = {Theme.PRIMARY, Theme.ACCENT, Theme.VIOLET, Theme.WARN};
        int i = 0;
        for (Map.Entry<ServiceType, Double> e : ctx.orders.revenueByService().entrySet()) {
            services.add(e.getKey().getLabel(), e.getValue(), cols[i++ % cols.length]);
        }
        services.play();

        recentIds.clear();
        List<Object[]> rows = new ArrayList<>();
        for (Order o : ctx.orders.all()) {
            if (rows.size() == 6) break;
            String name = ctx.customers.search("").stream().filter(cu -> cu.getId().equals(o.getCustomerId()))
                    .map(Customer::getName).findFirst().orElse("-");
            recentIds.add(o.getId());
            rows.add(new Object[]{o.getId(), name, o.getPieces() + " pcs",
                    new Badge(o.getStatus().getLabel(), Theme.statusColor(o.getStatus())), Money.whole(o.getTotal())});
        }
        recent.setRows(rows);
    }

    private Card chartCard(String title, String sub, JComponent chart) {
        Card card = new Card(14);
        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        head.add(Theme.label(title, Font.BOLD, 16, Theme.TEXT));
        head.add(Theme.label(sub, Font.PLAIN, 12.5f, Theme.MUTED));
        head.setBorder(new EmptyBorder(2, 4, 8, 0));
        card.add(head, BorderLayout.NORTH);
        chart.setPreferredSize(new Dimension(300, 150));
        card.add(chart, BorderLayout.CENTER);
        return wrap(card);
    }

    private Card recentCard() {
        Card card = new Card(14);
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JPanel t = new JPanel();
        t.setOpaque(false);
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.add(Theme.label("Recent orders", Font.BOLD, 16, Theme.TEXT));
        t.add(Theme.label("Double-click an order to open its invoice", Font.PLAIN, 12.5f, Theme.MUTED));
        head.add(t, BorderLayout.WEST);
        Btn all = new Btn("View all", Btn.Kind.GHOST);
        all.addActionListener(e -> nav.go("orders"));
        head.add(all, BorderLayout.EAST);
        head.setBorder(new EmptyBorder(2, 4, 8, 0));
        card.add(head, BorderLayout.NORTH);
        JScrollPane sp = recent.scroll();
        recent.setRowHeight(42);
        sp.setPreferredSize(new Dimension(300, 150));
        card.add(sp, BorderLayout.CENTER);
        return wrap(card);
    }

    /** Gives the card a little breathing room inside the grid. */
    private Card wrap(Card c) {
        return c;
    }

    private static class StatCard extends Card {
        private final JLabel value = Theme.label("0", Font.BOLD, 26, Theme.TEXT);
        private final JLabel sub = Theme.label(" ", Font.PLAIN, 12, Theme.MUTED);

        StatCard(String icon, Color color, String label) {
            super(new BorderLayout(14, 0), 12);
            JPanel text = new JPanel();
            text.setOpaque(false);
            text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
            text.add(Theme.label(label, Font.PLAIN, 13, Theme.MUTED));
            text.add(value);
            text.add(sub);
            JPanel iconWrap = new JPanel(new BorderLayout());
            iconWrap.setOpaque(false);
            iconWrap.add(new Icons.Bubble(icon, color, 52), BorderLayout.NORTH);
            add(iconWrap, BorderLayout.WEST);
            add(text, BorderLayout.CENTER);
        }

        void set(String v, String s) {
            value.setText(v);
            sub.setText(s);
        }
    }
}
