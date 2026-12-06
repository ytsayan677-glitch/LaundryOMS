package laundry.model;

import laundry.exception.InvalidStatusException;
import laundry.exception.ValidationException;
import laundry.util.Money;
import laundry.util.Validator;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A laundry order: items, schedule, billing rules and a status life-cycle. */
public class Order implements Exportable {
    public static final double GST_RATE = 0.05;
    public static final double EXPRESS_RATE = 0.25;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final String id;
    private final String customerId;
    private final List<OrderItem> items = new ArrayList<>();
    private final LocalDate orderDate;
    private LocalDate dueDate;
    private OrderStatus status = OrderStatus.RECEIVED;
    private boolean express;
    private Discount discount;
    private double amountPaid;
    private String notes;

    public Order(String id, String customerId, LocalDate orderDate, LocalDate dueDate,
                 boolean express, Discount discount, String notes) {
        this.id = id;
        this.customerId = customerId;
        this.orderDate = orderDate;
        this.dueDate = dueDate;
        this.express = express;
        this.discount = discount == null ? new NoDiscount() : discount;
        this.notes = notes == null ? "" : notes;
    }

    // ---- items (method overloading) -------------------------------------------------

    public void addItem(OrderItem item) {
        for (OrderItem existing : items) {
            if (existing.sameKind(item)) {
                existing.increase(item.getQuantity());
                return;
            }
        }
        items.add(item);
    }

    public void addItem(GarmentType garment, ServiceType service, int quantity) {
        addItem(new OrderItem(garment, service, quantity));
    }

    public void removeItem(int index) {
        if (index >= 0 && index < items.size()) items.remove(index);
    }

    public List<OrderItem> getItems() { return Collections.unmodifiableList(items); }

    public int getPieces() {
        int n = 0;
        for (OrderItem i : items) n += i.getQuantity();
        return n;
    }

    // ---- billing ----------------------------------------------------------------------

    public double getSubtotal() {
        double s = 0;
        for (Billable b : items) s += b.getAmount();
        return Validator.round2(s);
    }

    public double getExpressCharge() {
        return express ? Validator.round2(getSubtotal() * EXPRESS_RATE) : 0;
    }

    public double getDiscountAmount() {
        double base = getSubtotal() + getExpressCharge();
        return Validator.round2(Math.min(discount.amountOff(base), base));
    }

    public double getTax() {
        return Validator.round2((getSubtotal() + getExpressCharge() - getDiscountAmount()) * GST_RATE);
    }

    public double getTotal() {
        return Validator.round2(getSubtotal() + getExpressCharge() - getDiscountAmount() + getTax());
    }

    public double getBalance() {
        return Validator.round2(getTotal() - amountPaid);
    }

    public boolean isFullyPaid() { return getBalance() <= 0.009; }

    // ---- behaviour ----------------------------------------------------------------------

    public void advance() throws InvalidStatusException {
        OrderStatus next = status.next();
        if (next == null) {
            throw new InvalidStatusException("Order " + id + " is already " + status.getLabel().toLowerCase() + ".");
        }
        status = next;
    }

    public void cancel() throws InvalidStatusException {
        if (status.isFinal()) {
            throw new InvalidStatusException("A " + status.getLabel().toLowerCase() + " order cannot be cancelled.");
        }
        status = OrderStatus.CANCELLED;
    }

    public void recordPayment(double amount) throws ValidationException {
        if (status == OrderStatus.CANCELLED) throw new ValidationException("Cancelled orders cannot accept payments.");
        if (amount <= 0) throw new ValidationException("Payment must be greater than zero.");
        if (amount > getBalance() + 0.009) {
            throw new ValidationException("Payment exceeds the balance due (" + Money.fmt(getBalance()) + ").");
        }
        amountPaid = Validator.round2(amountPaid + amount);
    }

    // ---- accessors ------------------------------------------------------------------------

    public String getId() { return id; }
    public String getCustomerId() { return customerId; }
    public LocalDate getOrderDate() { return orderDate; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public OrderStatus getStatus() { return status; }
    /** Used by the storage layer when loading saved orders. */
    public void setStatus(OrderStatus status) { this.status = status; }
    public boolean isExpress() { return express; }
    public Discount getDiscount() { return discount; }
    public double getAmountPaid() { return amountPaid; }
    public void setAmountPaid(double paid) { this.amountPaid = paid; }
    public String getNotes() { return notes; }

    public boolean isOverdue() {
        return status.isActive() && dueDate.isBefore(LocalDate.now());
    }

    @Override
    public String toInvoiceText(Customer c) {
        String line = "=".repeat(54);
        String thin = "-".repeat(54);
        StringBuilder sb = new StringBuilder();
        sb.append(line).append('\n');
        sb.append(center("FRESHFOLD LAUNDRY SERVICE", 54)).append('\n');
        sb.append(center("Tax Invoice / Order Receipt", 54)).append('\n');
        sb.append(line).append('\n');
        sb.append(String.format("Order No : %-18s Date : %s%n", id, orderDate.format(DATE)));
        sb.append(String.format("Customer : %s%n", c == null ? "-" : c.getName()));
        sb.append(String.format("Phone    : %-18s Due  : %s%n", c == null ? "-" : c.getPhone(), dueDate.format(DATE)));
        sb.append(String.format("Status   : %s%s%n", status.getLabel(), express ? "  (EXPRESS)" : ""));
        sb.append(thin).append('\n');
        sb.append(String.format("%-24s %4s %10s %11s%n", "Item", "Qty", "Rate", "Amount"));
        sb.append(thin).append('\n');
        for (OrderItem i : items) {
            String name = i.getGarment().getLabel() + " (" + i.getService().getLabel() + ")";
            if (name.length() > 24) name = name.substring(0, 23) + ".";
            sb.append(String.format("%-24s %4d %10.2f %11.2f%n", name, i.getQuantity(), i.getUnitPrice(), i.getAmount()));
        }
        sb.append(thin).append('\n');
        sb.append(row("Subtotal", getSubtotal()));
        if (express) sb.append(row("Express charge (25%)", getExpressCharge()));
        if (getDiscountAmount() > 0) sb.append(row("Discount (" + discount.describe() + ")", -getDiscountAmount()));
        sb.append(row("GST @ 5%", getTax()));
        sb.append(thin).append('\n');
        sb.append(row("TOTAL", getTotal()));
        sb.append(row("Paid", amountPaid));
        sb.append(row("Balance due", getBalance()));
        sb.append(line).append('\n');
        if (!notes.isBlank()) sb.append("Note: ").append(notes).append('\n');
        sb.append(center("Thank you for choosing FreshFold!", 54)).append('\n');
        return sb.toString();
    }

    private static String row(String label, double value) {
        return String.format("%-40s %13.2f%n", label, value);
    }

    private static String center(String s, int width) {
        int pad = Math.max(0, (width - s.length()) / 2);
        return " ".repeat(pad) + s;
    }
}
