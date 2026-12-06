package laundry.ui.panels;

import laundry.exception.LaundryException;
import laundry.model.Customer;
import laundry.ui.AppContext;
import laundry.ui.Navigator;
import laundry.ui.Page;
import laundry.ui.widgets.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class CustomersPanel extends Page {
    private final Field search = new Field("Search by name, phone or ID…");
    private final ModernTable table = new ModernTable("ID", "Name", "Phone", "E-mail", "Address", "Orders", "Points");
    private final JLabel count = Theme.label("", Font.PLAIN, 12.5f, Theme.MUTED);
    private List<Customer> shown = new ArrayList<>();

    public CustomersPanel(AppContext ctx, Navigator nav) {
        super(ctx, nav);
        search.setPreferredSize(new Dimension(340, 42));
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { reload(); }
            public void removeUpdate(DocumentEvent e) { reload(); }
            public void changedUpdate(DocumentEvent e) { reload(); }
        });

        Btn add = new Btn("+  Add customer");
        add.addActionListener(e -> edit(null));
        Btn edit = new Btn("Edit", Btn.Kind.SECONDARY);
        edit.addActionListener(e -> editSelected());
        Btn del = new Btn("Delete", Btn.Kind.SECONDARY);
        del.addActionListener(e -> deleteSelected());

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.add(search, BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(del);
        right.add(edit);
        right.add(add);
        bar.add(right, BorderLayout.EAST);
        add(bar, BorderLayout.NORTH);

        table.widths(80, 170, 120, 190, 260, 70, 70);
        table.rightAlign(5, 6);
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) editSelected(); }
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

    @Override public String title() { return "Customers"; }

    @Override public String subtitle() { return "Everyone who has ever dropped clothes at your counter."; }

    @Override
    public void onShow() {
        reload();
    }

    private void reload() {
        shown = ctx.customers.search(search.getText());
        List<Object[]> rows = new ArrayList<>();
        for (Customer c : shown) {
            rows.add(new Object[]{c.getId(), c.getName(), c.getPhone(), c.getEmail().isEmpty() ? "—" : c.getEmail(),
                    c.getAddress().isEmpty() ? "—" : c.getAddress(), ctx.orders.countForCustomer(c.getId()), c.getLoyaltyPoints()});
        }
        table.setRows(rows);
        count.setText(shown.size() + (shown.size() == 1 ? " customer" : " customers"));
    }

    private Customer selected() {
        int r = table.getSelectedRow();
        return r >= 0 && r < shown.size() ? shown.get(r) : null;
    }

    private void edit(Customer c) {
        CustomerDialog d = new CustomerDialog(window(), ctx, c);
        d.setVisible(true);
        if (d.getSaved() != null) {
            reload();
            Toast.success(window(), c == null ? "Customer added" : "Customer updated");
        }
    }

    private void editSelected() {
        Customer c = selected();
        if (c == null) {
            Toast.error(window(), "Select a customer first");
            return;
        }
        edit(c);
    }

    private void deleteSelected() {
        Customer c = selected();
        if (c == null) {
            Toast.error(window(), "Select a customer first");
            return;
        }
        if (!Dialogs.confirm(window(), "Delete customer?", "Remove " + c.getName() + " permanently? This cannot be undone.", "Delete", true)) {
            return;
        }
        try {
            ctx.customers.delete(c.getId());
            reload();
            Toast.success(window(), "Customer deleted");
        } catch (LaundryException ex) {
            Dialogs.error(window(), ex.getMessage());
        }
    }
}
