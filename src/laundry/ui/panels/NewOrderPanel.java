package laundry.ui.panels;

import laundry.exception.LaundryException;
import laundry.exception.ValidationException;
import laundry.model.*;
import laundry.service.OrderService;
import laundry.ui.AppContext;
import laundry.ui.Navigator;
import laundry.ui.Page;
import laundry.ui.widgets.*;
import laundry.util.Money;
import laundry.util.Validator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Order entry screen with a live bill preview. */
public class NewOrderPanel extends Page {
    private final Combo<Customer> customerBox = new Combo<>();
    private final Combo<GarmentType> garmentBox = new Combo<>(GarmentType.values());
    private final Combo<ServiceType> serviceBox = new Combo<>(ServiceType.values());
    private final Combo<String> discountType = new Combo<>("No discount", "Percentage (%)", "Flat amount (₹)");
    private final Field discountValue = new Field("0");
    private final Field notes = new Field("e.g. handle with care, no starch");
    private final Field advance = new Field("0");
    private final JCheckBox express = new JCheckBox("Express  (+25%, half the time)");
    private final Stepper qty = Stepper.quantity();
    private Stepper due = Stepper.dates(LocalDate.now());
    private final JPanel dueHolder = new JPanel(new BorderLayout());
    private final JLabel rate = Theme.label("", Font.PLAIN, 13, Theme.MUTED);
    private final ModernTable itemsTable = new ModernTable("Garment", "Service", "Qty", "Rate", "Amount");
    private final List<OrderItem> items = new ArrayList<>();
    private boolean dueTouched;
    private boolean autoDue;

    // bill labels
    private final JLabel lSub = bill(false), lExp = bill(false), lDisc = bill(false), lTax = bill(false);
    private final JLabel lTotal = Theme.label("₹0.00", Font.BOLD, 30, Theme.TEXT);
    private final JLabel lAdv = bill(false), lBal = bill(true);
    private final JLabel lCount = Theme.label("0 pieces", Font.PLAIN, 13, Theme.MUTED);
    private final JLabel error = Theme.label(" ", Font.PLAIN, 12.5f, Theme.DANGER);

    public NewOrderPanel(AppContext ctx, Navigator nav) {
        super(ctx, nav);

        // left column
        JPanel left = new JPanel(new BorderLayout(0, 6));
        left.setOpaque(false);
        left.add(detailsCard(), BorderLayout.NORTH);
        left.add(itemsCard(), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(left, BorderLayout.CENTER);
        JPanel rightWrap = new JPanel(new BorderLayout());
        rightWrap.setOpaque(false);
        rightWrap.setPreferredSize(new Dimension(350, 100));
        rightWrap.add(summaryCard(), BorderLayout.CENTER);
        body.add(rightWrap, BorderLayout.EAST);
        add(body, BorderLayout.CENTER);

        // behaviour
        garmentBox.addActionListener(e -> updateRate());
        serviceBox.addActionListener(e -> updateRate());
        express.addActionListener(e -> { autoSuggestDue(); refreshBill(); });
        discountType.addActionListener(e -> refreshBill());
        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshBill(); }
            public void removeUpdate(DocumentEvent e) { refreshBill(); }
            public void changedUpdate(DocumentEvent e) { refreshBill(); }
        };
        discountValue.getDocument().addDocumentListener(dl);
        advance.getDocument().addDocumentListener(dl);
        updateRate();
    }

    @Override public String title() { return "New Order"; }

    @Override public String subtitle() { return "Pick a customer, add garments and the bill is calculated live."; }

    @Override
    public void onShow() {
        Customer keep = (Customer) customerBox.getSelectedItem();
        customerBox.removeAllItems();
        for (Customer c : ctx.customers.all()) {
            customerBox.addItem(c);
            if (keep != null && c.getId().equals(keep.getId())) customerBox.setSelectedItem(c);
        }
        refreshBill();
    }

    // ---- UI building ----------------------------------------------------------------------

    private Card detailsCard() {
        Card card = new Card(12);
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        JLabel heading = Theme.label("Customer & schedule", Font.BOLD, 16, Theme.TEXT);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(heading);
        box.add(Box.createVerticalStrut(12));

        JPanel custRow = new JPanel(new BorderLayout(10, 0));
        custRow.setOpaque(false);
        customerBox.setPreferredSize(new Dimension(300, 42));
        custRow.add(customerBox, BorderLayout.CENTER);
        Btn newCust = new Btn("+ New", Btn.Kind.SECONDARY);
        newCust.addActionListener(e -> {
            CustomerDialog d = new CustomerDialog(window(), ctx, null);
            d.setVisible(true);
            if (d.getSaved() != null) {
                onShow();
                for (int i = 0; i < customerBox.getItemCount(); i++) {
                    if (customerBox.getItemAt(i).getId().equals(d.getSaved().getId())) customerBox.setSelectedIndex(i);
                }
                Toast.success(window(), "Customer added");
            }
        });
        custRow.add(newCust, BorderLayout.EAST);
        custRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(labeled("Customer", custRow));
        box.add(Box.createVerticalStrut(10));

        dueHolder.setOpaque(false);
        dueHolder.add(due, BorderLayout.WEST);
        wireDue();
        express.setOpaque(false);
        express.setFont(Theme.font(Font.PLAIN, 13f));
        express.setFocusPainted(false);
        JPanel row2 = new JPanel(new GridLayout(1, 2, 16, 0));
        row2.setOpaque(false);
        row2.add(labeled("Due date", dueHolder));
        row2.add(labeled("Turnaround", express));
        row2.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(row2);
        box.add(Box.createVerticalStrut(10));

        JPanel disc = new JPanel(new BorderLayout(8, 0));
        disc.setOpaque(false);
        disc.add(discountType, BorderLayout.CENTER);
        discountValue.setPreferredSize(new Dimension(90, 42));
        disc.add(discountValue, BorderLayout.EAST);
        JPanel row3 = new JPanel(new GridLayout(1, 2, 16, 0));
        row3.setOpaque(false);
        row3.add(labeled("Discount", disc));
        row3.add(labeled("Advance payment (₹)", advance));
        row3.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(row3);
        box.add(Box.createVerticalStrut(10));
        box.add(labeled("Notes", notes));
        card.add(box, BorderLayout.CENTER);
        return card;
    }

    private Card itemsCard() {
        Card card = new Card(12);
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Theme.label("Items", Font.BOLD, 16, Theme.TEXT), BorderLayout.WEST);
        head.add(lCount, BorderLayout.EAST);

        JPanel adder = new JPanel(new GridBagLayout());
        adder.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 0, 8, 10);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridy = 0;
        g.gridx = 0; g.weightx = 1;
        adder.add(garmentBox, g);
        g.gridx = 1; g.weightx = 1;
        adder.add(serviceBox, g);
        g.gridx = 2; g.weightx = 0;
        adder.add(qty, g);
        g.gridx = 3; g.insets = new Insets(8, 0, 8, 0);
        Btn add = new Btn("Add item");
        add.addActionListener(e -> addItem());
        adder.add(add, g);
        JPanel rateRow = new JPanel(new BorderLayout());
        rateRow.setOpaque(false);
        rateRow.add(rate, BorderLayout.WEST);
        Btn remove = new Btn("Remove selected", Btn.Kind.GHOST);
        remove.addActionListener(e -> removeSelected());
        rateRow.add(remove, BorderLayout.EAST);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        head.setAlignmentX(Component.LEFT_ALIGNMENT);
        adder.setAlignmentX(Component.LEFT_ALIGNMENT);
        rateRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(head);
        top.add(adder);
        top.add(rateRow);
        top.add(Box.createVerticalStrut(6));
        card.add(top, BorderLayout.NORTH);

        itemsTable.rightAlign(2, 3, 4);
        itemsTable.setRowHeight(42);
        JScrollPane sp = itemsTable.scroll();
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private Card summaryCard() {
        Card card = new Card(14);
        JPanel box = new JPanel(new GridBagLayout());
        box.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 0, 5, 0);
        g.gridwidth = 2;
        g.gridx = 0;
        box.add(Theme.label("Bill summary", Font.BOLD, 16, Theme.TEXT), g);
        g.gridy++;
        box.add(Box.createVerticalStrut(8), g);
        g.gridy++;
        g.gridwidth = 1;
        row(box, g, "Subtotal", lSub);
        row(box, g, "Express charge", lExp);
        row(box, g, "Discount", lDisc);
        row(box, g, "GST (5%)", lTax);
        g.gridx = 0; g.gridwidth = 2;
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.BORDER);
        box.add(sep, g);
        g.gridy++;
        box.add(Theme.label("Total payable", Font.PLAIN, 13, Theme.MUTED), g);
        g.gridy++;
        box.add(lTotal, g);
        g.gridy++;
        g.gridwidth = 1;
        row(box, g, "Advance paid", lAdv);
        row(box, g, "Balance due", lBal);
        g.gridx = 0; g.gridwidth = 2; g.weighty = 1; g.fill = GridBagConstraints.BOTH;
        box.add(Box.createVerticalGlue(), g);
        g.gridy++;
        g.weighty = 0; g.fill = GridBagConstraints.HORIZONTAL;
        box.add(error, g);
        g.gridy++;
        Btn place = new Btn("Place order");
        place.setFont(Theme.font(Font.BOLD, 15f));
        place.addActionListener(e -> place());
        box.add(place, g);
        g.gridy++;
        Btn clear = new Btn("Clear form", Btn.Kind.GHOST);
        clear.addActionListener(e -> reset());
        box.add(clear, g);
        card.add(box, BorderLayout.CENTER);
        return card;
    }

    private void row(JPanel box, GridBagConstraints g, String label, JLabel value) {
        g.gridx = 0; g.weightx = 1;
        box.add(Theme.label(label, Font.PLAIN, 13.5f, Theme.MUTED), g);
        g.gridx = 1; g.weightx = 0;
        value.setHorizontalAlignment(SwingConstants.RIGHT);
        box.add(value, g);
        g.gridy++;
    }

    private static JLabel bill(boolean bold) {
        return Theme.label("₹0.00", bold ? Font.BOLD : Font.PLAIN, 14, Theme.TEXT);
    }

    private static JPanel labeled(String label, JComponent c) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(Theme.label(label, Font.BOLD, 12.5f, Theme.TEXT), BorderLayout.NORTH);
        p.add(c, BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height + 6));
        return p;
    }

    // ---- logic -----------------------------------------------------------------------------

    private void wireDue() {
        due.onChange(() -> { if (!autoDue) dueTouched = true; });
    }

    private void updateRate() {
        GarmentType g = (GarmentType) garmentBox.getSelectedItem();
        ServiceType s = (ServiceType) serviceBox.getSelectedItem();
        if (g != null && s != null) {
            rate.setText(Money.fmt(PriceBook.rate(g, s)) + " per piece  ·  ready in about " + s.getTurnaroundDays() + " day(s)");
        }
    }

    private void addItem() {
        GarmentType g = (GarmentType) garmentBox.getSelectedItem();
        ServiceType s = (ServiceType) serviceBox.getSelectedItem();
        OrderItem it = new OrderItem(g, s, qty.getValue());
        boolean merged = false;
        for (OrderItem existing : items) {
            if (existing.sameKind(it)) {
                existing.increase(it.getQuantity());
                merged = true;
            }
        }
        if (!merged) items.add(it);
        qty.setValue(1);
        autoSuggestDue();
        refreshItems();
    }

    private void removeSelected() {
        int r = itemsTable.getSelectedRow();
        if (r < 0 || r >= items.size()) {
            Toast.error(window(), "Select an item in the list first");
            return;
        }
        items.remove(r);
        autoSuggestDue();
        refreshItems();
    }

    private void autoSuggestDue() {
        if (dueTouched) return;
        LocalDate d = OrderService.suggestDueDate(LocalDate.now(), items, express.isSelected());
        autoDue = true;
        due.setValue((int) java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), d));
        autoDue = false;
    }

    private void refreshItems() {
        List<Object[]> rows = new ArrayList<>();
        int pcs = 0;
        for (OrderItem i : items) {
            pcs += i.getQuantity();
            rows.add(new Object[]{i.getGarment().getLabel(), i.getService().getLabel(), i.getQuantity(),
                    Money.fmt(i.getUnitPrice()), Money.fmt(i.getAmount())});
        }
        itemsTable.setRows(rows);
        lCount.setText(pcs + (pcs == 1 ? " piece" : " pieces"));
        refreshBill();
    }

    /** Builds a throw-away order from the form so the bill can reuse the real billing rules. */
    private Order draft(boolean strict) throws ValidationException {
        Discount d = new NoDiscount();
        int type = discountType.getSelectedIndex();
        if (type > 0) {
            double v = Validator.amount(discountValue.getText(), "Discount");
            if (type == 1 && v > 100) throw new ValidationException("Discount percentage cannot exceed 100.");
            d = type == 1 ? new PercentDiscount(v) : new FlatDiscount(v);
        }
        Order o = new Order("DRAFT", "", LocalDate.now(), LocalDate.now().plusDays(due.getValue()), express.isSelected(), d, "");
        for (OrderItem i : items) o.addItem(new OrderItem(i.getGarment(), i.getService(), i.getQuantity(), i.getUnitPrice()));
        return o;
    }

    private void refreshBill() {
        Order o;
        try {
            o = draft(false);
            error.setText(" ");
        } catch (ValidationException e) {
            error.setText(e.getMessage());
            try {
                int keep = discountType.getSelectedIndex();
                discountType.setSelectedIndex(0);
                o = draft(false);
                discountType.setSelectedIndex(keep);
            } catch (ValidationException ignore) {
                return;
            }
        }
        lSub.setText(Money.fmt(o.getSubtotal()));
        lExp.setText(Money.fmt(o.getExpressCharge()));
        lDisc.setText(o.getDiscountAmount() > 0 ? "−" + Money.fmt(o.getDiscountAmount()) : Money.fmt(0));
        lDisc.setForeground(o.getDiscountAmount() > 0 ? Theme.SUCCESS : Theme.TEXT);
        lTax.setText(Money.fmt(o.getTax()));
        lTotal.setText(Money.fmt(o.getTotal()));
        double adv = 0;
        try {
            adv = Validator.amount(advance.getText(), "Advance");
        } catch (ValidationException ignored) {
            // shown when the order is placed
        }
        lAdv.setText(Money.fmt(adv));
        lBal.setText(Money.fmt(Math.max(0, o.getTotal() - adv)));
    }

    private void place() {
        try {
            Customer c = (Customer) customerBox.getSelectedItem();
            if (c == null) throw new ValidationException("Please select a customer (or add a new one).");
            Order d = draft(true);
            double adv = Validator.amount(advance.getText(), "Advance payment");
            if (items.isEmpty()) throw new ValidationException("Add at least one item to the order.");
            if (adv > d.getTotal() + 0.009) throw new ValidationException("Advance cannot be more than the total of " + Money.fmt(d.getTotal()) + ".");
            Validator.text(notes.getText(), 120, "Notes");
            Order saved = ctx.orders.create(c.getId(), items, d.getDueDate(), d.isExpress(), d.getDiscount(), notes.getText().trim());
            if (adv > 0) ctx.orders.pay(saved.getId(), adv);
            Toast.success(window(), "Order " + saved.getId() + " placed");
            reset();
            nav.openOrder(saved.getId());
        } catch (LaundryException ex) {
            error.setText(ex.getMessage());
            Toast.error(window(), "Could not place the order");
        }
    }

    private void reset() {
        items.clear();
        express.setSelected(false);
        discountType.setSelectedIndex(0);
        discountValue.setText("");
        advance.setText("");
        notes.setText("");
        qty.setValue(1);
        dueTouched = false;
        autoSuggestDue();
        due.setValue(0);
        refreshItems();
        error.setText(" ");
    }
}
