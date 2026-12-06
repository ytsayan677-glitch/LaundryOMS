package laundry.ui.panels;

import laundry.exception.LaundryException;
import laundry.model.Customer;
import laundry.model.Order;
import laundry.model.OrderStatus;
import laundry.ui.AppContext;
import laundry.ui.Navigator;
import laundry.ui.Page;
import laundry.ui.widgets.*;
import laundry.util.Money;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class OrdersPanel extends Page {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final Field search = new Field("Search by order ID or customer…");
    private final Combo<String> statusBox = new Combo<>();
    private final ModernTable table = new ModernTable("Order", "Customer", "Pcs", "Placed", "Due", "Status", "Total", "Balance");
    private final JLabel count = Theme.label("", Font.PLAIN, 12.5f, Theme.MUTED);
    private List<Order> shown = new ArrayList<>();

    public OrdersPanel(AppContext ctx, Navigator nav) {
        super(ctx, nav);
        search.setPreferredSize(new Dimension(320, 42));
        statusBox.addItem("All statuses");
        for (OrderStatus s : OrderStatus.values()) statusBox.addItem(s.getLabel());
        statusBox.setPreferredSize(new Dimension(170, 42));
        statusBox.addActionListener(e -> reload());
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { reload(); }
            public void removeUpdate(DocumentEvent e) { reload(); }
            public void changedUpdate(DocumentEvent e) { reload(); }
        });

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        left.add(search);
        left.add(statusBox);

        Btn open = new Btn("Open invoice");
        open.addActionListener(e -> openSelected());
        Btn export = new Btn("Export CSV", Btn.Kind.SECONDARY);
        export.addActionListener(e -> exportCsv());
        Btn del = new Btn("Delete", Btn.Kind.SECONDARY);
        del.addActionListener(e -> deleteSelected());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(del);
        right.add(export);
        right.add(open);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        add(bar, BorderLayout.NORTH);

        table.widths(90, 170, 50, 110, 130, 130, 100, 100);
        table.rightAlign(2, 6, 7);
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) openSelected(); }
        });
        Card card = new Card(8);
        card.add(table.scroll(), BorderLayout.CENTER);
        JPanel foot = new JPanel(new BorderLayout());
        foot.setOpaque(false);
        foot.setBorder(new EmptyBorder(8, 10, 2, 10));
        foot.add(count, BorderLayout.WEST);
        card.add(foot, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
    }

    @Override public String title() { return "Orders"; }

    @Override public String subtitle() { return "Track every order from drop-off to delivery."; }

    @Override
    public void onShow() {
        reload();
    }

    /** Called by the main window to jump straight to an invoice. */
    public void open(String orderId) {
        reload();
        showDialog(orderId);
    }

    private OrderStatus filter() {
        int i = statusBox.getSelectedIndex();
        return i <= 0 ? null : OrderStatus.values()[i - 1];
    }

    private String customerName(String id) {
        try {
            return ctx.customers.get(id).getName();
        } catch (LaundryException e) {
            return "(deleted)";
        }
    }

    private void reload() {
        shown = ctx.orders.search(search.getText(), filter());
        List<Object[]> rows = new ArrayList<>();
        for (Order o : shown) {
            String due = o.getDueDate().format(DATE) + (o.isOverdue() ? "  · overdue" : "");
            rows.add(new Object[]{o.getId(), customerName(o.getCustomerId()), o.getPieces(), o.getOrderDate().format(DATE), due,
                    new Badge(o.getStatus().getLabel(), Theme.statusColor(o.getStatus())),
                    Money.fmt(o.getTotal()),
                    o.getStatus() == OrderStatus.CANCELLED ? "—" : o.isFullyPaid() ? "Paid" : Money.fmt(o.getBalance())});
        }
        table.setRows(rows);
        count.setText(shown.size() + (shown.size() == 1 ? " order" : " orders"));
    }

    private Order selected() {
        int r = table.getSelectedRow();
        return r >= 0 && r < shown.size() ? shown.get(r) : null;
    }

    private void openSelected() {
        Order o = selected();
        if (o == null) {
            Toast.error(window(), "Select an order first");
            return;
        }
        showDialog(o.getId());
    }

    private void showDialog(String id) {
        new OrderDialog(window(), ctx, id).setVisible(true);
        reload();
    }

    private void deleteSelected() {
        Order o = selected();
        if (o == null) {
            Toast.error(window(), "Select an order first");
            return;
        }
        if (!Dialogs.confirm(window(), "Delete order?", "Permanently delete order " + o.getId() + "? Cancel it instead if you want to keep a record.", "Delete", true)) {
            return;
        }
        try {
            ctx.orders.delete(o.getId());
            reload();
            Toast.success(window(), "Order deleted");
        } catch (LaundryException ex) {
            Dialogs.error(window(), ex.getMessage());
        }
    }

    private void exportCsv() {
        try {
            Path dir = Path.of("exports");
            Files.createDirectories(dir);
            Path file = dir.resolve("orders_" + LocalDate.now() + ".csv");
            StringBuilder sb = new StringBuilder("Order,Customer,Pieces,Placed,Due,Status,Total,Paid,Balance\n");
            for (Order o : shown) {
                sb.append(o.getId()).append(',').append('"').append(customerName(o.getCustomerId()).replace("\"", "'")).append('"').append(',')
                        .append(o.getPieces()).append(',').append(o.getOrderDate()).append(',').append(o.getDueDate()).append(',')
                        .append(o.getStatus().getLabel()).append(',').append(o.getTotal()).append(',')
                        .append(o.getAmountPaid()).append(',').append(o.getBalance()).append('\n');
            }
            Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
            Toast.success(window(), "Saved " + file.toString().replace('\\', '/'));
        } catch (IOException ex) {
            Dialogs.error(window(), "Could not write the export file: " + ex.getMessage());
        }
    }
}
