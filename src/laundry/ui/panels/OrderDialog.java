package laundry.ui.panels;

import laundry.exception.LaundryException;
import laundry.model.*;
import laundry.ui.AppContext;
import laundry.ui.widgets.*;
import laundry.util.Money;
import laundry.util.Validator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.print.PrinterException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Invoice / order details window with status tracker and actions. */
public class OrderDialog extends JDialog {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final AppContext ctx;
    private final String orderId;

    public OrderDialog(Window owner, AppContext ctx, String orderId) {
        super(owner, "Order " + orderId, ModalityType.APPLICATION_MODAL);
        this.ctx = ctx;
        this.orderId = orderId;
        setSize(880, 780);
        setLocationRelativeTo(owner);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        build();
    }

    private void build() {
        final Order order;
        try {
            order = ctx.orders.get(orderId);
        } catch (LaundryException e) {
            Dialogs.error(this, e.getMessage());
            dispose();
            return;
        }
        Customer found = null;
        try {
            found = ctx.customers.get(order.getCustomerId());
        } catch (LaundryException ignored) {
            // customer record was removed - the invoice still shows the order
        }
        final Customer customer = found;

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(26, 30, 22, 30));

        // header
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JPanel hl = new JPanel();
        hl.setOpaque(false);
        hl.setLayout(new BoxLayout(hl, BoxLayout.Y_AXIS));
        hl.add(Theme.label("Order " + order.getId(), Font.BOLD, 26, Theme.TEXT));
        hl.add(Theme.label("Placed " + order.getOrderDate().format(DATE) + "   ·   Due " + order.getDueDate().format(DATE)
                + (order.isExpress() ? "   ·   EXPRESS" : ""), Font.PLAIN, 13.5f, Theme.MUTED));
        head.add(hl, BorderLayout.WEST);
        JPanel pillWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        pillWrap.setOpaque(false);
        pillWrap.add(new Pill(order.getStatus().getLabel(), Theme.statusColor(order.getStatus())));
        head.add(pillWrap, BorderLayout.EAST);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(head);
        top.add(Box.createVerticalStrut(18));
        Tracker tracker = new Tracker(order.getStatus());
        tracker.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(tracker);
        top.add(Box.createVerticalStrut(18));
        top.add(infoRow(order, customer));
        root.add(top, BorderLayout.NORTH);

        // items + bill
        JPanel mid = new JPanel(new BorderLayout(20, 0));
        mid.setOpaque(false);
        ModernTable items = new ModernTable("Item", "Service", "Qty", "Rate", "Amount");
        items.setRowHeight(40);
        items.rightAlign(2, 3, 4);
        items.widths(150, 110, 50, 80, 90);
        List<Object[]> rows = new ArrayList<>();
        for (OrderItem i : order.getItems()) {
            rows.add(new Object[]{i.getGarment().getLabel(), i.getService().getLabel(), i.getQuantity(),
                    Money.fmt(i.getUnitPrice()), Money.fmt(i.getAmount())});
        }
        items.setRows(rows);
        JScrollPane sp = items.scroll();
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        mid.add(sp, BorderLayout.CENTER);
        mid.add(billPanel(order), BorderLayout.EAST);
        root.add(mid, BorderLayout.CENTER);

        root.add(footer(order, customer), BorderLayout.SOUTH);
        setContentPane(root);
        revalidate();
        repaint();
    }

    private JComponent infoRow(Order order, Customer c) {
        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(infoBox("CUSTOMER", c == null ? "(deleted customer)" : c.getName(),
                c == null ? "" : c.getPhone() + (c.getAddress().isEmpty() ? "" : "  ·  " + c.getAddress())));
        String pay = order.getStatus() == OrderStatus.CANCELLED ? "Cancelled" : order.isFullyPaid() ? "Paid in full"
                : "Balance " + Money.fmt(order.getBalance());
        row.add(infoBox("PAYMENT", pay, "Received " + Money.fmt(order.getAmountPaid()) + " of " + Money.fmt(order.getTotal())
                + (order.getNotes().isBlank() ? "" : "   ·   Note: " + order.getNotes())));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        return row;
    }

    private JComponent infoBox(String label, String main, String sub) {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.hints(g.create());
                g2.setColor(new Color(0xF8FAFC));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 16, 16));
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(12, 16, 12, 16));
        p.add(Theme.label(label, Font.BOLD, 11, Theme.MUTED));
        p.add(Box.createVerticalStrut(3));
        p.add(Theme.label(main, Font.BOLD, 15.5f, Theme.TEXT));
        JLabel s = Theme.label("<html><body style='width:300px'>" + sub + "</body></html>", Font.PLAIN, 12.5f, Theme.MUTED);
        p.add(s);
        return p;
    }

    private JComponent billPanel(Order o) {
        JPanel p = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.hints(g.create());
                g2.setColor(new Color(0xF8FAFC));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 16, 16));
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(16, 18, 16, 18));
        p.setPreferredSize(new Dimension(270, 100));
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 0;
        g.insets = new Insets(4, 0, 4, 0);
        g.fill = GridBagConstraints.HORIZONTAL;
        line(p, g, "Subtotal", Money.fmt(o.getSubtotal()), false, Theme.TEXT);
        if (o.isExpress()) line(p, g, "Express (+25%)", Money.fmt(o.getExpressCharge()), false, Theme.TEXT);
        if (o.getDiscountAmount() > 0) line(p, g, "Discount (" + o.getDiscount().describe() + ")", "−" + Money.fmt(o.getDiscountAmount()), false, Theme.SUCCESS);
        line(p, g, "GST (5%)", Money.fmt(o.getTax()), false, Theme.TEXT);
        g.gridx = 0; g.gridwidth = 2;
        p.add(Box.createVerticalStrut(6), g);
        g.gridy++;
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.BORDER);
        p.add(sep, g);
        g.gridy++;
        g.gridwidth = 1;
        line(p, g, "Total", Money.fmt(o.getTotal()), true, Theme.TEXT);
        line(p, g, "Paid", Money.fmt(o.getAmountPaid()), false, Theme.SUCCESS);
        line(p, g, "Balance due", Money.fmt(o.getBalance()), true, o.isFullyPaid() ? Theme.SUCCESS : Theme.DANGER);
        g.gridx = 0; g.gridwidth = 2; g.weighty = 1;
        p.add(Box.createVerticalGlue(), g);
        return p;
    }

    private void line(JPanel p, GridBagConstraints g, String l, String v, boolean bold, Color color) {
        g.gridwidth = 1;
        g.weighty = 0;
        g.gridx = 0; g.weightx = 1;
        p.add(Theme.label(l, bold ? Font.BOLD : Font.PLAIN, bold ? 15 : 13.5f, bold ? Theme.TEXT : Theme.MUTED), g);
        g.gridx = 1; g.weightx = 0;
        JLabel val = Theme.label(v, Font.BOLD, bold ? 17 : 13.5f, color);
        val.setHorizontalAlignment(SwingConstants.RIGHT);
        p.add(val, g);
        g.gridy++;
    }

    private JComponent footer(Order order, Customer customer) {
        JPanel f = new JPanel(new BorderLayout());
        f.setOpaque(false);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        Btn bill = new Btn("View / print bill", Btn.Kind.SECONDARY);
        bill.addActionListener(e -> new laundry.ui.bill.BillDialog(this, order, customer).setVisible(true));
        left.add(bill);
        f.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        if (order.getStatus().isActive()) {
            Btn cancel = new Btn("Cancel order", Btn.Kind.SECONDARY);
            cancel.addActionListener(e -> cancelOrder());
            right.add(cancel);
        }
        if (order.getStatus() != OrderStatus.CANCELLED && !order.isFullyPaid()) {
            Btn pay = new Btn("Record payment", Btn.Kind.SUCCESS);
            pay.addActionListener(e -> pay(order));
            right.add(pay);
        }
        if (order.getStatus().next() != null) {
            Btn adv = new Btn(order.getStatus().getActionLabel());
            adv.addActionListener(e -> advance());
            right.add(adv);
        }
        Btn close = new Btn("Close", Btn.Kind.GHOST);
        close.addActionListener(e -> dispose());
        right.add(close);
        f.add(right, BorderLayout.EAST);
        return f;
    }

    // ---- actions ------------------------------------------------------------------------

    private void advance() {
        try {
            Order o = ctx.orders.advance(orderId);
            build();
            Toast.success(this, "Order is now " + o.getStatus().getLabel().toLowerCase());
        } catch (LaundryException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private void cancelOrder() {
        if (!Dialogs.confirm(this, "Cancel this order?", "Order " + orderId + " will be marked as cancelled and can no longer be processed.", "Cancel order", true)) {
            return;
        }
        try {
            ctx.orders.cancel(orderId);
            build();
            Toast.success(this, "Order cancelled");
        } catch (LaundryException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private void pay(Order order) {
        String in = Dialogs.prompt(this, "Record payment", "Amount received (balance due " + Money.fmt(order.getBalance()) + "):",
                String.format("%.2f", order.getBalance()));
        if (in == null) return;
        try {
            double amt = Validator.amount(in, "Amount");
            ctx.orders.pay(orderId, amt);
            build();
            Toast.success(this, Money.fmt(amt) + " received");
        } catch (LaundryException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private void print(Order o, Customer c) {
        JTextArea area = new JTextArea(o.toInvoiceText(c));
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 10));
        try {
            area.print();
        } catch (PrinterException ex) {
            Dialogs.error(this, "Printing failed: " + ex.getMessage());
        }
    }

    private void saveInvoice(Order o, Customer c) {
        try {
            Path dir = Path.of("invoices");
            Files.createDirectories(dir);
            Path file = dir.resolve(o.getId() + ".txt");
            Files.writeString(file, o.toInvoiceText(c), StandardCharsets.UTF_8);
            Toast.success(this, "Saved to invoices/" + file.getFileName());
        } catch (IOException ex) {
            Dialogs.error(this, "Could not save the invoice: " + ex.getMessage());
        }
    }

    // ---- status tracker ---------------------------------------------------------------------

    private static class Tracker extends JComponent {
        private static final OrderStatus[] STEPS = {OrderStatus.RECEIVED, OrderStatus.PROCESSING, OrderStatus.READY, OrderStatus.DELIVERED};
        private final OrderStatus status;

        Tracker(OrderStatus status) {
            this.status = status;
            setPreferredSize(new Dimension(300, 64));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.hints(g.create());
            int w = getWidth();
            if (status == OrderStatus.CANCELLED) {
                g2.setColor(Theme.alpha(Theme.DANGER, 25));
                g2.fill(new RoundRectangle2D.Double(0, 8, w, 48, 16, 16));
                g2.setColor(Theme.DANGER);
                g2.setFont(Theme.font(Font.BOLD, 14f));
                g2.drawString("This order was cancelled.", 20, 38);
                g2.dispose();
                return;
            }
            int cur = java.util.Arrays.asList(STEPS).indexOf(status);
            int pad = 60;
            double gap = (w - 2 * pad) / (double) (STEPS.length - 1);
            for (int i = 0; i < STEPS.length; i++) {
                double x = pad + gap * i;
                if (i < STEPS.length - 1) {
                    g2.setColor(i < cur ? Theme.SUCCESS : new Color(0xE2E8F0));
                    g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine((int) x + 16, 22, (int) (x + gap) - 16, 22);
                }
                boolean done = i < cur || status == OrderStatus.DELIVERED, now = i == cur;
                Color c = done ? Theme.SUCCESS : now ? Theme.statusColor(status) : new Color(0xCBD5E1);
                if (now && status != OrderStatus.DELIVERED) {
                    g2.setColor(Theme.alpha(c, 50));
                    g2.fill(new Ellipse2D.Double(x - 19, 3, 38, 38));
                }
                g2.setColor(done || now ? c : Color.WHITE);
                g2.fill(new Ellipse2D.Double(x - 13, 9, 26, 26));
                g2.setColor(c);
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new Ellipse2D.Double(x - 13, 9, 26, 26));
                if (done) {
                    Icons.draw(g2, "check", x - 9, 13, 18, Color.WHITE);
                } else if (now) {
                    g2.setColor(Color.WHITE);
                    g2.fill(new Ellipse2D.Double(x - 4, 18, 8, 8));
                }
                g2.setColor(done || now ? Theme.TEXT : Theme.MUTED);
                g2.setFont(Theme.font(now ? Font.BOLD : Font.PLAIN, 12.5f));
                String s = STEPS[i].getLabel();
                g2.drawString(s, (float) (x - g2.getFontMetrics().stringWidth(s) / 2.0), 58);
            }
            g2.dispose();
        }
    }
}
