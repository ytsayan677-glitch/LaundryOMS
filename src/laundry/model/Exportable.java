package laundry.model;

/** Anything that can be rendered as a printable invoice. */
public interface Exportable {
    String toInvoiceText(Customer customer);
}
